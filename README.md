# KStreamsMatchers

Set of [Hamcrest](https://hamcrest.org/) custom matchers for testing Kafka Streams applications.

`kstreamsmatchers` helps you to write fluent and concise tests.

[![Build Status](https://github.com/RoRoche/kstreamsmatchers/actions/workflows/build-java.yml/badge.svg)](https://github.com/RoRoche/kstreamsmatchers/actions)
[![Python CI](https://github.com/RoRoche/kstreamsmatchers/actions/workflows/python.yml/badge.svg)](https://github.com/RoRoche/kstreamsmatchers/actions/workflows/python.yml)
![Nodes.js CI](https://github.com/RoRoche/kstreamsmatchers/actions/workflows/build-npm.yml/badge.svg)

![EO principles respected here](https://www.elegantobjects.org/badge.svg)
[![DevOps By Rultor.com](https://www.rultor.com/b/RoRoche/kstreamsmatchers)](https://www.rultor.com/p/RoRoche/kstreamsmatchers)
![We recommend IntelliJ IDEA](https://www.elegantobjects.org/intellij-idea.svg)

[![PDD status](https://www.0pdd.com/svg?name=RoRoche/kstreamsmatchers)](https://www.0pdd.com/p?name=RoRoche/kstreamsmatchers)

[![codecov](https://codecov.io/github/RoRoche/kstreamsmatchers/graph/badge.svg?branch=main)](https://app.codecov.io/github/RoRoche/kstreamsmatchers)
[![Mutation testing badge](https://img.shields.io/endpoint?style=flat&url=https%3A%2F%2Fbadge-api.stryker-mutator.io%2Fgithub.com%2FRoRoche%2Fkstreamsmatchers%2Fmain)](https://dashboard.stryker-mutator.io/reports/github.com/RoRoche/kstreamsmatchers/main)

[![Hits-of-Code](https://hitsofcode.com/github/RoRoche/kstreamsmatchers?branch=main)](https://hitsofcode.com/github/RoRoche/kstreamsmatchers/view?branch=main)

[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=bugs)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=ncloc)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=sqale_index)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=RoRoche_kstreamsmatchers&metric=vulnerabilities)](https://sonarcloud.io/summary/new_code?id=RoRoche_kstreamsmatchers)

![nullfree status](https://youshallnotpass.dev/nullfree/RoRoche/kstreamsmatchers)
![staticfree status](https://youshallnotpass.dev/staticfree/RoRoche/kstreamsmatchers)
![allfinal status](https://youshallnotpass.dev/allfinal/RoRoche/kstreamsmatchers)
![allpublic status](https://youshallnotpass.dev/allpublic/RoRoche/kstreamsmatchers)
![setterfree status](https://youshallnotpass.dev/setterfree/RoRoche/kstreamsmatchers)
![nomultiplereturn status](https://youshallnotpass.dev/nomultiplereturn/RoRoche/kstreamsmatchers)

[![Maven Central](https://img.shields.io/maven-central/v/com.github.roroche/kstreamsmatchers.svg?label=Maven%20Central)](https://search.maven.org/artifact/com.github.roroche/kstreamsmatchers)
[![Javadoc](https://javadoc.io/badge2/com.github.roroche/kstreamsmatchers/javadoc.svg)](https://javadoc.io/doc/com.github.roroche/kstreamsmatchers)

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/RoRoche/kstreamsmatchers/blob/main/LICENSE)

## ✨ Features

- A custom Hamcrest matcher to check the contents of records coming from TopologyTestDriver.
- A custom Hamcrest matcher to check the contents of records consumed from a topic.
- Hamcrest matchers for `KeyValueStore`, `WindowStore` and `SessionStore`.
- Architecture tests against `Topology.describe()` without a broker or test driver.
- A JUnit 5 extension to create, inject, and close a configured `TopologyTestDriver` for each test.

## 📥 Installation

Add the dependency to your project:

```xml
<dependency>
    <groupId>com.github.roroche</groupId>
    <artifactId>kstreamsmatchers</artifactId>
    <version>${latest.version}</version>
    <scope>test</scope>
</dependency>
```

## 🚀 Usage

1. When dealing with `TopologyTestDriver`, you can use the `OutputTopicContains` matcher to check the contents of the output topic:

```java
TopologyTestDriver driver = new TopologyTestDriver(topology, config);
TestOutputTopic<String, Long> outputTopic = driver.createOutputTopic(/*...*/);
MatcherAssert.assertThat(
        outputTopic,
        new OutputTopicContains<>(
                new KeyValue<>("hello", 1L),
                new KeyValue<>("kafka", 2L),
                new KeyValue<>("streams", 1L)
        )
);
```

2. When dealing with a real Kafka topic, you can use the `ConsumerPolls` matcher to check the contents of the topic:

```java
KafkaConsumer<String, Long> consumer = new KafkaConsumer<>(/*...*/);
consumer.subscribe(Collections.singletonList("output-topic"));
MatcherAssert.assertThat(
        consumer,
        new ConsumerPolls<>(
                new KeyValue<>("hello", 1L),
                new KeyValue<>("kafka", 2L),
                new KeyValue<>("streams", 1L)
        )
);
```

3. To remove `TopologyTestDriver` setup and cleanup boilerplate, use the JUnit 5 `@TopologyTest` extension.

Provide the driver configuration as an [eoconfig](https://github.com/RoRoche/eoconfig) `Configuration`:

```java
final class PassThroughConfiguration implements Configuration {

    @Override
    public Properties properties() {
        final Properties props = new Properties();
        props.setProperty(
            StreamsConfig.APPLICATION_ID_CONFIG,
            "pass-through-test"
        );
        props.setProperty(
            StreamsConfig.BOOTSTRAP_SERVERS_CONFIG,
            "dummy:1234"
        );
        return props;
    }
}
```

Provide the topology as a [Cactoos](https://github.com/yegor256/cactoos) `Scalar<Topology>`:

```java
final class PassThroughTopology implements Scalar<Topology> {

    @Override
    public Topology value() {
        final StreamsBuilder builder = new StreamsBuilder();
        builder.stream("input-topic").to("output-topic");
        return builder.build();
    }
}
```

Then declare both once on the test class and inject the driver where needed:

```java
@TopologyTest(
    configuration = PassThroughConfiguration.class,
    topology = PassThroughTopology.class
)
final class PassThroughTopologyTest {

    @Test
    void forwardsRecords(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        final TestInputTopic<String, String> input = driver.createInputTopic(
            "input-topic",
            Serdes.String().serializer(),
            Serdes.String().serializer()
        );
        final TestOutputTopic<String, String> output = driver.createOutputTopic(
            "output-topic",
            Serdes.String().deserializer(),
            Serdes.String().deserializer()
        );
        input.pipeInput("key", "value");
        MatcherAssert.assertThat(
            output,
            new OutputTopicContains<>(new KeyValue<>("key", "value"))
        );
    }
}
```

The extension creates a fresh `TopologyTestDriver` before each test and closes it afterwards.

### Topology architecture as code

Give important processors, stores and endpoints stable names when you build
your topology. Turn the connections that matter to your application into
JUnit assertions. These tests inspect Kafka's public `TopologyDescription`
without starting a broker or a `TopologyTestDriver`.

For example, an order service reads from `orders`, writes to
`validated-orders` and uses `orders-store`. Check those resources together,
then verify that the validation processor owns the store reference.

```java
TopologyDescription graph = topology.describe();
MatcherAssert.assertThat(
    graph,
    new TopologyContains(
        new HasSourceTopic("orders"),
        new HasSinkTopic("validated-orders"),
        new HasStateStore("orders-store")
    )
);
MatcherAssert.assertThat(
    graph,
    new HasProcessorConnectedToStore("validate-order", "orders-store")
);
```

Each matcher also works alone or with Hamcrest `AllOf`, `AnyOf` and `IsNot`.
Use an exact name or a `Matcher<String>`. For connections, pass two names
or two matchers. Wrap an exact name in `IsEqual` when you mix the two.

```java
MatcherAssert.assertThat(
    graph,
    new AllOf<>(
        new HasProcessor("validate-order"),
        new HasConnection(new IsEqual<>("read-orders"), new StringStartsWith("validate-")),
        new IsNot<>(new HasConnection("read-orders", "write-orders"))
    )
);
```

- `HasConnection` checks a direct edge between **node names**, in the given
  direction. The example allows a path through validation but rejects a
  direct edge from the source to the sink.
- `HasSourceTopic` and `HasSinkTopic` check explicit **topic names**. On
  failure, they list source patterns or dynamic sink nodes separately.
  The matchers never run a topic extractor.
- `HasStateStore` looks for a store reference on a processor.
  `HasProcessorConnectedToStore` checks both names on the same processor.
  Global visibility alone does not establish a connection.
- The search includes global sources and their update processors.
  `HasSubtopologyCount(2)` counts the local graphs that Kafka reports.
  Global stores do not increase that count. You can also pass a `Matcher<Integer>`.

Use explicit names such as `Named.as("validate-order")` for DSL operations
that support them. Generated names can change when you edit the topology.
Keep record and store assertions for runtime questions, such as whether a
particular order passes validation.

### Compose record matchers

Define `IsValidatedOrder` as a Hamcrest `Matcher<Order>` in your application.
Reuse the same expectation with a test output topic and a Kafka consumer.

```java
Matcher<KafkaRecord<String, Order>> validated = new KeyValueMatches<>(
    new IsEqual<>("order-123"),
    new IsValidatedOrder()
);
MatcherAssert.assertThat(outputTopic, new OutputTopicContains<>(validated));
MatcherAssert.assertThat(consumer, new ConsumerPolls<>(validated));
```

Each constructor argument describes one record in order. Use Hamcrest `AllOf` to
check the key, value and metadata of one record. This example expects a validated order
followed by its deletion.

```java
MatcherAssert.assertThat(
    outputTopic,
    new OutputTopicContains<>(
        new AllOf<KafkaRecord<String, Order>>(
            validated,
            new HasHeaders("source", "shop".getBytes(StandardCharsets.UTF_8)),
            new HasTimestamp(new IsEqual<>(1700000000000L))
        ),
        new AllOf<KafkaRecord<String, Order>>(
            new HasKey<>("order-123"),
            new IsTombstone()
        )
    )
);
```

- Use `HasKey` or `HasValue` alone to check one field. Both accept a value or a Hamcrest matcher.
- `HasHeaders` checks the last header with the given name and accepts bytes or a byte array matcher.
- `HasTimestamp` checks epoch milliseconds. A missing test record time or Kafka's
  `NO_TIMESTAMP` fails the match. A tombstone has a null value.
- Pass `timeout` and `interval` before the record matchers to customize `ConsumerPolls`.
  Existing `KeyValue` constructors still check exact equality.

Each `OutputTopicContains` or `ConsumerPolls` instance reads one batch per source
and reuses it for repeated checks and mismatch descriptions. Create a fresh
source matcher for the next batch. You can reuse the record matchers.

### Read a failed assertion

For an order that still awaits validation, the old message combined the
expectation and the business matcher's explanation.

#### Before

```text
Expected: iterable containing [(Key matching "order-123" and Value matching validated order)]
     but: was item 0: Value matching validated order still pending
```

#### After

```text
Expected: records in order [(Key matching "order-123" and Value matching validated order)]
     but: was item mismatch at index 0: key matched; value: still pending
```

Indexes start at zero. For different batch sizes, look for `missing record`
or `unexpected extra record` at the first difference. For equal sizes,
`out of order` means the records match the expectations in another order.
The check uses Hamcrest's any-order matching. Use distinct expectations
when order matters, since broad matchers can overlap.

#### Capture a repeatable batch

Hamcrest calls `matches` and `describeMismatch` separately. Reading a topic
drains it, and polling advances the consumer. The source matchers keep
an immutable list of the first batch from each source for their lifetime. Scope them to one
test. A consumer timeout still throws `ConditionTimeoutException` with the
expected and received counts. The partial batch remains available for diagnosis.

To keep the assertion independent of the source, capture the batch once
and reuse `RecordsInOrder` with a list of expectations.

```java
List<KafkaRecord<String, Order>> batch = outputTopic.readRecordsToList()
    .stream().map(KafkaRecord::new).toList();
MatcherAssert.assertThat(batch, new RecordsInOrder<>(new ListOf<>(validated)));
```

For a consumer, use `List.copyOf(new PolledRecords<>(consumer, policy))`.
These copies are shallow. Keep keys, values and headers stable during the
assertion. Store matchers query live state, so pause writes while checking it.
Store diagnostics show up to three distinct examples in lexical order.

Equality mismatches limit key and value previews to 160 characters and
show up to 64 bytes of the requested header as UTF-8. These limits do not
redact secrets. For sensitive fields, use a custom matcher that describes
the rule and failure without printing the data. Avoid sensitive literals
in expectations.

### Check state stores

Reuse a domain matcher with the stores that your topology populates.
Each assertion reads the current state without changing it.

```java
Matcher<KafkaRecord<String, Order>> order = new KeyValueMatches<>(
    new IsEqual<>("order-123"), new IsValidatedOrder()
);
MatcherAssert.assertThat(
    driver.getKeyValueStore("orders-store"),
    new StoreContains<>(order)
);
MatcherAssert.assertThat(
    driver.getKeyValueStore("orders-store"),
    new StoreDoesNotContainKey<>("order-456")
);
```

`StoreContains` accepts a match anywhere in the store and allows extra entries.
Use Hamcrest `AllOf` with one `StoreContains` per expectation. Each expectation
searches independently, so the same entry can match both. Store entries
have no Kafka record headers.

```java
KeyValueStore<String, Order> orders = driver.getKeyValueStore("orders-store");
MatcherAssert.assertThat(
    orders,
    new AllOf<>(new StoreContainsKey<>("order-123"), new StoreHasSize(1L))
);
MatcherAssert.assertThat(driver.getKeyValueStore("pending"), new StoreIsEmpty());
```

`StoreHasSize` counts all entries for an exact result. It never uses
`approximateNumEntries()`. `StoreIsEmpty` checks whether a first entry exists.

#### Windows and sessions

`WindowStoreContains` checks window **start times** between two inclusive
`Instant` bounds. A window that starts before the range and overlaps it does
not qualify. Use `HasTimestamp` to match the start in epoch milliseconds.

```java
MatcherAssert.assertThat(
    driver.getWindowStore("orders-by-minute"),
    new WindowStoreContains<>(
        Instant.ofEpochMilli(60000L),
        Instant.ofEpochMilli(120000L),
        new AllOf<>(order, new HasTimestamp(new IsEqual<>(60000L)))
    )
);
```

`SessionStoreContains` checks the entry, start and end on **one stored entry**.
Both boundary matchers receive epoch milliseconds. The record time is the
window start. Neither matcher requires a particular iteration order.

```java
MatcherAssert.assertThat(
    driver.getSessionStore("order-sessions"),
    new SessionStoreContains<>(
        order, new IsEqual<>(1000L), new IsEqual<>(1500L)
    )
);
```

## 🤝 Contributing

Contributions are welcome!

If you'd like to report a bug, suggest a feature, or submit a pull request, please read our
👉 **[Contributing Guide](CONTRIBUTING.md)**

It contains everything you need to know about:

- Development setup
- Coding standards
- Commit conventions
- Pull request process
- Quality requirements

Thank you for helping improve `kstreamsmatchers` 🚀

## ⭐ Star History

<a href="https://www.star-history.com/?repos=RoRoche%2Fkstreamsmatchers&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=RoRoche/kstreamsmatchers&type=date&theme=dark&legend=top-left&sealed_token=Lh-m6hR_5QWYhMPoyOfgmeuTSInchCtX2pbzZjZVG2fCUZ2caO5jzwQwMT3gqn3rXCwtaMrld0lrCAqITwrYfWKxAQyHFLpEPKQ_gI_JqdWRDw5S6u7eVA" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=RoRoche/kstreamsmatchers&type=date&legend=top-left&sealed_token=Lh-m6hR_5QWYhMPoyOfgmeuTSInchCtX2pbzZjZVG2fCUZ2caO5jzwQwMT3gqn3rXCwtaMrld0lrCAqITwrYfWKxAQyHFLpEPKQ_gI_JqdWRDw5S6u7eVA" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=RoRoche/kstreamsmatchers&type=date&legend=top-left&sealed_token=Lh-m6hR_5QWYhMPoyOfgmeuTSInchCtX2pbzZjZVG2fCUZ2caO5jzwQwMT3gqn3rXCwtaMrld0lrCAqITwrYfWKxAQyHFLpEPKQ_gI_JqdWRDw5S6u7eVA" />
 </picture>
</a>

## 📄 License

Distributed under the MIT License. See [LICENSE](LICENSE) for more information.
