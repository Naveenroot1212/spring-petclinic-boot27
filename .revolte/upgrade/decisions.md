# Decisions

| # | Decision | Why | Source |
|---|---|---|---|
| 1 | Updated the MySQL dependency to `com.mysql:mysql-connector-j` during the 2.7.18 hop. | Spring Boot 2.7.18 no longer manages the legacy MySQL coordinate, so the build could not resolve its version. The replacement is also the Boot 3 coordinate named in the plan. | Spring Boot migration plan |
| 2 | Migrated persistence, validation, and JAXB imports to `jakarta.*`, including the existing validator test imports. | Spring Boot 3 / Spring Framework 6 require the Jakarta namespaces. Only test import lines changed; assertions and setup remain unchanged. | Spring Boot 3.0 migration plan |
| 3 | Added `jakarta.xml.bind:jakarta.xml.bind-api` to Maven and Gradle builds. | JAXB annotations are no longer supplied by the JDK or the Boot 3 starter set, and compilation failed without the explicit API dependency. | Java and Jakarta migration plan |
| 4 | Changed build-info `java.source` and `java.target` values from Maven compiler properties to `${java.version}`. | Spring Boot 3.3's build-info goal rejected the old properties because they resolve to null in this build. | Spring Boot 3.3 build output |
| 5 | Updated JaCoCo from 0.8.7 to 0.8.12 for the Java 21 hop. | JaCoCo 0.8.7 cannot instrument Java 21 class files (major version 65). | Java 21 build output |
| 6 | Updated the Gradle wrapper to 8.5 and CI/devcontainer Java pins to Java 21. | Gradle 7.5.1 does not support Java 21, and the final runtime pin must be consistent across supported build and development environments. | Upgrade plan |
| 7 | Added a servlet filter that removes a trailing slash before dispatching requests. | Spring Framework 6 no longer matches trailing slashes by default; the verifier found that the old application served the trailing-slash owner, vet, and actuator URLs with 200, so compatibility is required. | Spring Framework 6 behavior risk; verifier findings |
| 8 | Kept `javax.cache:cache-api`. | The plan explicitly identifies JCache 1.1 as separate from the Jakarta namespace migration; Ehcache cache startup remains successful. | Upgrade plan |
| 9 | Disabled generation of `git.properties` while retaining the build-info contributor. | Boot 3.3 exposes a `git` object when the generated file is present, while the baseline `/actuator/info` response contains only `build`; disabling generation preserves that response shape. | Actuator comparison; verifier findings |

## Left for a person

- Review and modernize the existing Thymeleaf templates using complete fragment expressions and `th:insert` instead of deprecated syntax.
- Consider adding an explicit version for the existing `pl.project13.maven:git-commit-id-plugin` to remove Maven's effective-model warning.
- The Boot 3.3 build exposes 14 actuator endpoints versus 13 on Boot 2.7; review the deliberately broad `management.endpoints.web.exposure.include=*` policy.

## Verification

- Maven package/test passed on Temurin 17 at the Boot 3.0 and Boot 3.3 hops.
- Maven test passed on Temurin 21 with 41 tests: 40 passed and 1 skipped, matching the baseline.
- The final application initialized JPA, Ehcache, H2, and the actuator successfully on Java 21.
