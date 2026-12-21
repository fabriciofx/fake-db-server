<!--
SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
SPDX-License-Identifier: MIT
-->

# Fake DB Server

[![EO principles respected here](https://www.elegantobjects.org/badge.svg)](https://www.elegantobjects.org)

[![Maven Central](https://img.shields.io/maven-central/v/com.github.fabriciofx/fake-db-server.svg)](https://central.sonatype.com/artifact/com.github.fabriciofx/fake-db-server)
[![Javadoc](https://www.javadoc.io/badge/com.github.fabriciofx/fake-db-server.svg)](https://www.javadoc.io/doc/com.github.fabriciofx/fake-db-server)
[![Build](https://github.com/fabriciofx/fake-db-server/actions/workflows/java-build-with-docker.yml/badge.svg)](https://github.com/fabriciofx/fake-db-server/actions/workflows/java-build-with-docker.yml)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE.txt)

## Introduction

**Fake DB Server** is a Java library that provides disposable database servers
for tests. A test starts a server, gets a `javax.sql.DataSource` from it, and
throws everything away when it ends.

| Server         | Database   | Runs in                        | Needs Docker |
|----------------|------------|--------------------------------|--------------|
| `H2Server`     | H2         | memory, inside the JVM         | no           |
| `SqliteServer` | SQLite     | memory, inside the JVM         | no           |
| `MysqlServer`  | MySQL      | a container (`Testcontainers`) | yes          |
| `PgsqlServer`  | PostgreSQL | a container (`Testcontainers`) | yes          |

All of them implement the same interface, so the same test can run on any of
these databases.

## How to use

Add the dependency to your `pom.xml`:

```xml
<dependency>
  <groupId>com.github.fabriciofx</groupId>
  <artifactId>fake-db-server</artifactId>
  <version>0.0.4</version>
  <scope>test</scope>
</dependency>
```

It requires Java 21 or later. `MysqlServer` and `PgsqlServer` also require a
running [Docker](https://www.docker.com/).

### Quick start

A complete [JUnit](https://junit.org/) test, with a database that is created
from an SQL script:

```java
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.server.H2Server;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class BookTest {

    @Test
    void findsBook() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(
                    new TextOf(
                        """
                        CREATE TABLE book (id INT, title VARCHAR(50));
                        INSERT INTO book VALUES (1, 'Dom Casmurro');
                        """
                    )
                )
            )
        ) {
            server.start();
            try (
                Connection connection = server.resource().getConnection();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(
                    "SELECT title FROM book WHERE id = 1"
                )
            ) {
                rows.next();
                Assertions.assertEquals(
                    "Dom Casmurro",
                    rows.getString("title"),
                    "Book was not found"
                );
            }
        }
    }
}
```

## API

| Interface   | Represents                               | Implementations                                                          |
|-------------|------------------------------------------|--------------------------------------------------------------------------|
| `Server<T>` | a server that can be started and stopped | `H2Server`, `SqliteServer`, `MysqlServer`, `PgsqlServer`, `Servers`      |
| `Source`    | a `DataSource` that knows its URL        | `H2Source`, `SqliteSource`, `MysqlSource`, `PgsqlSource`                 |
| `Script<T>` | SQL code that initializes a database     | `SqlScript`, `EmptyScript`                                               |
| `Url`       | the JDBC URL of a database               | `H2Url`, `MemH2Url`, `SqliteUrl`, `MemSqliteUrl`, `MysqlUrl`, `PgsqlUrl` |
| `Param<T>`  | a validated parameter of a JDBC URL      | `H2Param`, `SqliteParam`, `MysqlParam`, `PgsqlParam`                     |

### Server

```java
public interface Server<T> extends AutoCloseable {
    void start() throws Exception;
    void stop() throws Exception;
    T resource() throws Exception;
    boolean alive();
    void close() throws IOException;
}
```

- `start()` starts the server and applies its script. It does nothing if the
  server is alive, so the script is applied only once;
- `resource()` provides a new `Source` on each call, always to the same
  database;
- `alive()` tells whether the server has started and has not been stopped;
- `stop()` and `close()` stop the server and discard its data.

A server can be shared by many threads. Its starts and stops take turns, and
concurrent starts wait until the first of them leaves the server ready.

To change the database, change the server:

```java
try (Server<Source> server = new PgsqlServer()) {
    server.start();
    final DataSource source = server.resource();
}
```

`H2Server` and `SqliteServer` create their database with a random name, unless
one is given:

```java
new H2Server(
    new TextOf("library"),
    new SqlScript(new ResourceOf("schema.sql"))
);
```

`MysqlServer` and `PgsqlServer` run the latest image of their database, unless
a container is given. The container is created on the first use of the server:

```java
new PgsqlServer(
    () -> new PostgreSQLContainer("postgres:17"),
    new SqlScript(new ResourceOf("schema.sql"))
);
```

### Script

`SqlScript` accepts the SQL code as a `Text` or an `Input`, both from
[Cactoos](https://github.com/yegor256/cactoos). For example, from a file in the
classpath:

```java
new MysqlServer(
    new SqlScript(
        new ResourceOf("schema.sql")
    )
);
```

Lines that start with `--` or `//` are ignored. Statements are split at every
`;`, so a script cannot have a `;` inside a string or a stored procedure.

### Servers

`Servers` handles many servers as a single one. It starts the servers that are
not alive yet, provides the resources of all of them, and stops them all, even
if one of them fails to stop:

```java
final Script<Source> script = new SqlScript(
    new TextOf("CREATE TABLE city (name VARCHAR(50))")
);
try (
    Server<Iterable<Source>> servers = new Servers<>(
        new H2Server(script),
        new MysqlServer(script),
        new PgsqlServer(script)
    )
) {
    servers.start();
    for (final Source source : servers.resource()) {
        System.out.println(source.url().asString());
    }
}
```

### Source

A `Source` can also be used without a server, to connect to a database that
already exists:

```java
final Source memory = new H2Source("library");
final Source file = new H2Source(new H2Url(Path.of("target/library")));
final Source sqlite = new SqliteSource(
    new SqliteUrl(Path.of("target/library.db"))
);
final Source mysql = new MysqlSource(
    "localhost", 3306, "library", "user", "secret"
);
final Source pgsql = new PgsqlSource(
    "localhost", 5432, "library", "user", "secret"
);
```

Each of these arguments can also be given as a `Text`. It is read only once,
on its first use, and every later use, from any thread, gets the same value:

```java
final Source pgsql = new PgsqlSource(
    new TextOf("localhost"),
    5432,
    new TextOf("library"),
    new TextOf("user"),
    new TextOf("secret")
);
```

### Url and Param

A `Url` accepts only the parameters of its own database. The value of a
parameter can be of any type, such as a text, a number or a boolean. The name of
a parameter is validated when the URL is used, and so is its value, except in
H2:

```java
final Url pgsql = new PgsqlUrl(
    "localhost",
    5432,
    "library",
    new PgsqlParam<>("sslmode", "disable"),
    new PgsqlParam<>("loginTimeout", 10)
);
pgsql.asString();
```

It builds this URL:

```text
jdbc:postgresql://localhost:5432/library?sslmode=disable&loginTimeout=10
```

`MysqlUrl` is built in the same way. Both of them also take the hostname and
the name of the database as a `Text`, as do `MemH2Url` and `MemSqliteUrl` with
the name of the database:

```java
final Url mysql = new MysqlUrl(
    new TextOf("localhost"),
    3306,
    new TextOf("library"),
    new MysqlParam<>("connectTimeout", 5000)
);
```

Some URLs have defaults:

- `MemH2Url` keeps the database alive between connections and creates a schema
  with the same name. Each default is replaced by a parameter with the same
  name;
- `MemSqliteUrl` shares the database between connections. SQLite discards it
  when the last connection is closed, so `SqliteServer` keeps one open until it
  stops;
- `MysqlUrl` adds `useSSL=false` and `serverTimezone=UTC`, unless one of them is
  given.

## Contributing

Fork the repository, make the changes and open a pull request. Before that, run
the full build, which needs JDK 21 or later and a running Docker:

```bash
mvn clean verify -Pqulice
```

## License

Fake DB Server is licensed under the [MIT License](LICENSE.txt).
