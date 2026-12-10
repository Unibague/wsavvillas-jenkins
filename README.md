# webserviceavvillas

This project uses Quarkus, the Supersonic Subatomic Java Framework.

## Transaction history authentication

`GET /transactionHistory` requires the `token-google` header with a Google access
token. The server verifies the token with Google and requires a positive remaining
lifetime and an email in the exact `unibague.edu.co` domain. Missing, invalid or
expired tokens, external accounts and verification failures return HTTP 401 before
the transaction history is queried.

The controller and its authentication filter share the `@GoogleAuthenticated`
name binding, so protection does not depend on the URL string format. The existing
SOAP services retain their own security configuration.

Use JDK 17 (the project's Java version) to run the authentication unit tests and
HTTP regression tests:

```shell
./gradlew test
```

The regression tests mock Google verification and the transaction use case; they
do not require real Google tokens or read transaction data.

If you want to learn more about Quarkus, please visit its website: https://quarkus.io/ .

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./gradlew quarkusDev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at http://localhost:8080/q/dev/.

## Packaging and running the application

The application can be packaged using:

```shell script
./gradlew build
```

It produces the `quarkus-run.jar` file in the `build/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `build/quarkus-app/lib/` directory.

The application is now runnable using `java -jar build/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./gradlew build -Dquarkus.package.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar build/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./gradlew build -Dquarkus.package.type=native
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./gradlew build -Dquarkus.package.type=native -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./build/webserviceavvillas-1.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult https://quarkus.io/guides/gradle-tooling.

## Related Guides

- Camel CXF ([guide](https://camel.apache.org/camel-quarkus/latest/reference/extensions/cxf-soap.html)): Expose SOAP
  WebServices using Apache CXF or connect to external WebServices using CXF WS client
- Camel XML Security
  Sign ([guide](https://camel.apache.org/camel-quarkus/latest/reference/extensions/xmlsecurity.html)): Sign XML payloads
  using the XML signature specification
