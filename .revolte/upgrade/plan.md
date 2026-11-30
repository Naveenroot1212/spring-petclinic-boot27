# Upgrade plan: spring-petclinic

- Requested: Java 21 and Spring Boot 3.3
- Current: Java 8 source target (CI matrix 8/11/17; baseline executed with Temurin 17.0.21.1 on arm64), Spring Boot 2.7.3, Maven Wrapper 3.8.6
- Reachable target: FULL — Java 21 and Spring Boot 3.3.x
- Risk: MEDIUM — 3 points: three or more ordered upgrade hops, one dependency-coordinate replacement, and at least two behavior changes requiring endpoint comparison. Coverage is high (96.3%) and no security configuration was found.
- Baseline commit: 0f64e329a2ce681968d2c6e3d3f96c2bf43ca4a2

## Runtimes (installed under /tmp/revolte-upgrade/runtimes, see the runtime-setup skill)
| Runtime | Version | Home | Env file | Used for |
|---|---|---|---|---|
| Java | Temurin 17.0.21.1 | /tmp/revolte-upgrade/runtimes/jdk-17-arm/Contents/Home | current.env | baseline and Boot 2.7 compatibility checks |
| Java | Temurin 17.0.21.1 | /tmp/revolte-upgrade/runtimes/jdk-17-arm/Contents/Home | java-17.env | Spring Boot 3.0/3.1/3.2/3.3 hops |
| Java | Temurin 21.0.13.1 LTS | /tmp/revolte-upgrade/runtimes/jdk-21-arm/Contents/Home | target.env | final Java 21 and Spring Boot 3.3 verification |

The repository pins Java 8 in `pom.xml`, Java 11 in `build.gradle`, Java 17 in `.devcontainer/Dockerfile`, and CI tests Java 8, 11, and 17. The Java 8/11 x64 downloads were not executable on this arm64 host; the Maven baseline therefore uses the installed arm64 Java 17 while retaining the current Java 8 source target. The requested Boot 3 path requires Java 17 or newer.

## Commands
- CI build: `source /tmp/revolte-upgrade/runtimes/current.env && ./mvnw -B package`
- Baseline tests: `source /tmp/revolte-upgrade/runtimes/current.env && ./mvnw -B test`
- Dependency report: `source /tmp/revolte-upgrade/runtimes/current.env && ./mvnw -B dependency:tree`
- Start/health: `source /tmp/revolte-upgrade/runtimes/current.env && java -jar target/spring-petclinic-2.7.3.jar`; health at `http://localhost:8080/actuator/health`

## Baseline
- Tests: 41 run, 40 pass, 0 fail, 1 skipped; failing before the upgrade: none.
- Coverage: 96.3% line coverage from JaCoCo (234 covered, 9 missed).
- Build/test logs and reports: `/tmp/revolte-upgrade/baseline/`
- Startup health: `/actuator/health` returned `{"status":"UP"}`.
- `./mvnw -B verify` ran all tests successfully but exceeded the sandbox timeout while downloading a later Maven plugin; the successful `./mvnw -B test` baseline and package/startup checks are recorded separately.

## Hops
1. Java 8 source target / Boot 2.7.3 → Java 17 runtime while keeping Boot 2.7.3 — Boot 3 requires Java 17; establish the required runtime before changing the framework. Spring Boot 3.0 migration guide: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
2. Spring Boot 2.7.3 → latest Spring Boot 2.7.x — use the latest 2.7 maintenance line before the major migration so deprecations and dependency management are current. Guide: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
3. Spring Boot 2.7.x → 3.0.x — apply the Jakarta namespace and Spring Framework 6 migration, then rebuild and run the full baseline suite. Guide: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
4. Spring Boot 3.0.x → 3.3.x — advance through the 3.x minor release notes and resolve any documented deprecations before the requested 3.3 line. Release notes: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.3-Release-Notes
5. Java 17 → Java 21 — make Java 21 the final runtime after the Boot 3.3 build is working. Boot 3.3 system requirements: https://docs.spring.io/spring-boot/docs/3.3.0/reference/html/getting-started.html#system-requirements

## Dependencies
| Library | Current | Target | Replacement |
|---|---|---|---|
| Spring Boot parent and starters | 2.7.3 | 3.3.x | Boot-managed Spring Framework 6, Hibernate ORM 6, Tomcat 10.1, and Jakarta APIs |
| `mysql:mysql-connector-java` | 8.0.30 | Boot 3.3-managed MySQL Connector/J | Change coordinates to `com.mysql:mysql-connector-j`; this is the Boot 3 managed coordinate |
| `org.ehcache:ehcache` + `javax.cache:cache-api` | 3.10.0 + 1.1.1 | Boot 3.3-compatible versions | Keep JCache as `javax.cache` unless the selected Ehcache version requires otherwise; verify cache startup and `CacheConfiguration` |
| JAXB transitives | JAXB 2.3.6 transitively present today | Jakarta JAXB supplied/managed for Boot 3 | Update `javax.xml.bind` imports to `jakarta.xml.bind` and let Boot 3 dependency management provide the compatible API/runtime |
| `spring-javaformat-maven-plugin` | 0.0.31 | verify/update if incompatible with Java 21 | No replacement identified; validate plugin on each hop |

## Impact
| Item | Files | Hop |
|---|---:|---|
| `javax.persistence.*` → `jakarta.persistence.*` | 11 | Boot 2.7 → 3.0 |
| `javax.validation.*` → `jakarta.validation.*` | 7 | Boot 2.7 → 3.0 |
| `javax.xml.bind.annotation.*` → `jakarta.xml.bind.annotation.*` | 2 | Boot 2.7 → 3.0 |
| `javax.cache.*` | 1 | Retain unless the selected cache provider requires a different API |
| MySQL dependency coordinate | 1 build file | Boot 3 dependency alignment |

Total source/test files requiring Jakarta namespace review: 14. No `WebSecurityConfigurerAdapter`, `antMatchers`, `spring.redis.*`, or custom security configuration was found.

## Old names (must be gone after the upgrade)
- `javax.persistence.`
- `javax.validation.`
- `javax.xml.bind.`
- `mysql:mysql-connector-java`

Do not remove `javax.cache.` solely as part of the Jakarta migration; JCache 1.1 remains a separate API and is used by Ehcache configuration.

## Behaviour risks
| Change | Endpoints to compare |
|---|---|
| Spring Framework 6 changes URL path matching and trailing-slash behavior | Compare `/`, `/owners`, `/owners/find`, `/owners/new`, `/vets.html`, and both slash/no-slash variants in the old and new builds |
| Hibernate ORM 6/JPA 3 changes SQL generation, type handling, and schema validation defaults | Exercise owner/pet/visit create and update flows, `/owners/{id}`, and `/vets.html`; compare database initialization, validation errors, and rendered records |
| Spring Boot 3 actuator and observability defaults/API exposure may differ | Compare `/actuator/health`, `/actuator/info`, and the exposed endpoint list because `management.endpoints.web.exposure.include=*` is configured |

## Version pins to update
- `pom.xml`: parent `2.7.3` → `3.3.x`; `<java.version>1.8</java.version>` → `21`; `mysql:mysql-connector-java` → `com.mysql:mysql-connector-j`; review JAXB/Jakarta-compatible plugin and dependency versions.
- `build.gradle`: Spring Boot plugin `2.7.3` → `3.3.x`; dependency-management plugin to a Boot 3-compatible release; `sourceCompatibility 11` → `21`; MySQL coordinate if Gradle remains supported.
- `.github/workflows/maven-build.yml`: Java matrix `[8,11,17]` → include/standardize Java 21 after migration; update setup action/distribution if needed.
- `.devcontainer/Dockerfile`: `VARIANT=17-bullseye` and `JAVA_VERSION=17.0.4.1-ms` → Java 21 image/version.
- `gradle/wrapper/gradle-wrapper.properties`: verify the pinned Gradle version supports Java 21 and Spring Boot 3.3; update only if required by the Gradle build.

## Blockers
- None identified. The first hop is buildable and testable in the sandbox, all requested runtimes are installed from Eclipse Temurin with verified checksums, and the official migration path provides replacements for the namespace and MySQL-coordinate changes.

## Sources
- Spring Boot 3.0 Migration Guide — https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
- Spring Boot 3.3 Release Notes — https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.3-Release-Notes
- Spring Boot 3.3 System Requirements — https://docs.spring.io/spring-boot/docs/3.3.0/reference/html/getting-started.html#system-requirements
- Spring Boot 3.3 Reference Documentation — https://docs.spring.io/spring-boot/docs/3.3.0/reference/htmlsingle/
- Eclipse Temurin distributions and checksums — https://api.adoptium.net/v3/assets/latest/21/hotspot?os=mac&architecture=aarch64&image_type=jdk&vendor=eclipse
- Maven dependency tree — `/tmp/revolte-upgrade/baseline/dependency-tree.txt`
- Baseline reports — `/tmp/revolte-upgrade/baseline/`

## Verification notes
- The Upgrade Developer must not leave `javax.persistence`, `javax.validation`, or `javax.xml.bind` imports or the old MySQL coordinate anywhere in the final build.
- Preserve and rerun all 41 baseline tests; the one baseline skip must remain identified separately from upgrade failures.
- Compare the endpoint and cache behavior listed above on Java 17/Boot 3.3 and Java 21/Boot 3.3 before completion.
