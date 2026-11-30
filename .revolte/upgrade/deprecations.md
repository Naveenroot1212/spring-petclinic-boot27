# Deprecations still present

| Warning | Where | Guide's advice |
|---|---|---|
| Thymeleaf unwrapped fragment expressions such as `::menuItem (...)` are deprecated. | `src/main/resources/templates/fragments/layout.html` | Replace them with complete fragment expressions using `~{...}`. |
| Thymeleaf `th:include` / `data-th-include` is deprecated. | `src/main/resources/templates/fragments/layout.html` | Replace it with `th:insert` / `data-th-insert`. |
| `pl.project13.maven:git-commit-id-plugin` has no explicit plugin version. | Maven effective-model warning from `pom.xml` | Pin the plugin version to make the build model reproducible. |
| A Java agent is loaded dynamically during tests on Java 21; the JVM warns this will be disallowed by default in a future release. | Test execution through Mockito/Byte Buddy | Prefer explicit agent configuration or enable dynamic loading deliberately when the test toolchain is updated. |

These warnings do not cause test failures. The upgrade did not alter templates or test setup because those changes are outside the planned framework/runtime migration scope.
