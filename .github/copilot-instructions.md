# Copilot instructions for `kstreamsmatchers`

## Build, test, and lint commands

- Prefer `mise` tasks from repo root (`mise.toml` pins tool versions).
- Initial setup:
  - `mise trust`
  - `mise install`
  - `mise run setup`
- Main Java workflows:
  - `mise run test` — run unit tests (`mvn test`)
  - `mise run check` — full Java verification (`mvn -B -ntp clean verify`)
  - `mise run mutation` — PIT mutation testing
- Lint workflows:
  - `mise run lint` — all lint checks (Java + Node + Python tooling)
  - `mise run lint:java` — Java-specific checks (sortpom, license headers, NullAway compile, and Qulice/JTCOP/SpotBugs)
  - `mise run lint:node` — branch name + Markdown linting
  - `mise run lint:python` — YAML + Makefile checks
  - `mise run lint-fix` — auto-fix POM ordering and Java license headers
- Run a single test:
  - `mise exec -- mvn -Dtest=OutputTopicContainsTest test`
  - `mise exec -- mvn -Dtest=ConsumerPollsTest#matchesFromKeyValueVarargs test`
- Local hooks:
  - `.husky/pre-commit` runs `mise run lint:staged`
  - `.husky/commit-msg` runs `npx commitlint --edit "$1"`

## Testing standards

- Aim for 100 percent code coverage and a 100 percent PIT mutation score. Review uncovered branches and surviving mutants, then add or strengthen tests for the missing behavior.
- Write each unit test as a single statement containing one assertion. Compose the inputs and the call under test inside the assertion. Do not use the Arrange/Act/Assert pattern.
  Follow [Single Statement Unit Tests](https://www.yegor256.com/2017/05/17/single-statement-unit-tests.html).

## High-level architecture

- This repository is a Java library of Hamcrest matchers for Kafka Streams tests, plus a JUnit 5 extension for `TopologyTestDriver`.
- Core model:
  - `KafkaRecord<K,V>` adapts both `ConsumerRecord` and `TestRecord`.
  - `WithKey`, `WithValue`, and `WithHeaders` are capability interfaces used by matchers.
- Matcher layer (`com.github.roroche.kstreamsmatchers.matchers`):
  - Primitive matchers: `HasKey`, `HasValue`, `HasHeaders`, `IgnoreHeaders`.
  - Composite matcher: `HasRecord` combines header/key/value matching.
  - Topic/consumer matchers:
    - `OutputTopicContains` validates ordered records read from `TestOutputTopic`.
    - `ConsumerPolls` validates ordered records from a live `Consumer`, delegating polling to the `topics` package.
- Topic utilities (`com.github.roroche.kstreamsmatchers.topics`):
  - `PolledRecords` polls with Awaitility until it collects the expected record count or times out.
  - `PollingPolicy` + `SimplePollingPolicy` encapsulate timeout/interval/expected-size.
  - `PipedOutputTopic` pipes into `TestInputTopic` and returns `TestOutputTopic` for fluent topology assertions.
- JUnit extension (`com.github.roroche.kstreamsmatchers.extensions`):
  - `@TopologyTest` binds configuration (`Configuration`) + topology (`Scalar<Topology>`).
  - `TopologyTestDriverExtension` creates one `TopologyTestDriver` per test in `beforeEach`, injects it via `@WithTopologyTestDriver`, and closes it in `afterEach`.

## Key conventions in this codebase

- Follow Elegant Objects conventions in production code and tests. Use Cactoos `new ListOf<>(...)` (`org.cactoos.list.ListOf`) for list creation. Never use `List.of(...)`.
- Follow all `youshallnotpass` rules enabled in `pom.xml`. Run `mise exec -- mvn youshallnotpass:youshallnotpass` to check compliance.
- Keep all production code under `com.github.roroche` (`pom.xml` sets NullAway `AnnotatedPackages` to this namespace).
- Respect EO-oriented architecture rules enforced by tests/plugins:
  - classes should be abstract or final
  - fields should be final
  - avoid static methods
  - avoid private methods/getter-setter style APIs
  - declare public methods in interfaces where applicable
- Maintain MIT license headers on Java files; use `mise run lint-fix` when needed.
- Matchers should produce useful descriptions/mismatch descriptions (pattern used by `TypeSafeDiagnosingMatcher` classes such as `ConsumerPolls` and `OutputTopicContains`).
- For topology unit tests, prefer the existing `@TopologyTest` + `@WithTopologyTestDriver` pattern instead of manual driver lifecycle.
- Tooling validates branch naming, and branches must match:
  - `main`
  - `renovate/...`
  - `<type>/<issue-number>/<kebab-case-description>` where `<type>` is one of `feature|fix|hotfix|release|doc`.
