package java8;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.*;

/**
 * Debug lab for 1.md / 2.s1.2.md
 * Run each method from main() in the debugger; breakpoints are marked with "<-- BP".
 *
 * Handy JVM flag while debugging the parallel/common-pool parts (single worker => easy stepping):
 *   -Djava.util.concurrent.ForkJoinPool.common.parallelism=1
 */
public class StreamsAndFuturesDebugLab {

    /* ==================== domain ==================== */

    static class Person {
        private final int id;
        private final String name, department, role;
        private final int salary, age;

        Person(int id, String name, String department, String role, int salary, int age) {
            this.id = id; this.name = name; this.department = department;
            this.role = role; this.salary = salary; this.age = age;
        }
        public int getId()             { return id; }
        public String getName()        { return name; }
        public String getDepartment()  { return department; }
        public String getRole()        { return role; }
        public int getSalary()         { return salary; }
        public int getAge()            { return age; }
        @Override public String toString() { return name + "#" + id; }
    }

    static class Order {
        final int orderId, customerId;
        Order(int orderId, int customerId) { this.orderId = orderId; this.customerId = customerId; }
    }

    static class OrderSummary {
        final String customer, inventory;
        OrderSummary(String customer, String inventory) { this.customer = customer; this.inventory = inventory; }
        @Override public String toString() {
            return "OrderSummary{customer=" + customer + ", inventory=" + inventory + "}";
        }
    }

    static List<Person> people() {
        return Arrays.asList(
            new Person(1, "Alice",   "Eng",   "Dev",     120_000, 30),
            new Person(2, "Bob",     "Eng",   "Dev",      95_000, 26),
            new Person(3, "Charlie", "Eng",   "Lead",    150_000, 40),
            new Person(4, "Diana",   "Sales", "Rep",      80_000, 35),
            new Person(5, "Eve",     "Sales", "Manager", 110_000, 45),
            new Person(6, "Frank",   "HR",    "Rep",      70_000, 28)
        );
    }

    /* ==================== helpers ==================== */

    static ThreadFactory namedFactory(String prefix) {
        AtomicInteger n = new AtomicInteger();
        return r -> new Thread(r, prefix + "-" + n.incrementAndGet());
    }

    static void log(String msg) {
        System.out.println("    [" + Thread.currentThread().getName() + "] " + msg);
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /* ==================== PART A: stream collectors ==================== */

    // A1 — toMap basics + map supplier
    static void a1_toMap() {
        System.out.println("\n--- A1: toMap ---");
        List<Person> people = people();

        Map<Integer, String> idToName = people.stream()
            .collect(Collectors.toMap(Person::getId, Person::getName));      // <-- BP1
        System.out.println("plain             -> " + idToName);

        Map<Integer, String> ordered = people.stream()
            .collect(Collectors.toMap(
                Person::getId,
                Person::getName,
                (existing, replacement) -> existing,      // <-- BP2: merge fn (never called here)
                LinkedHashMap::new));                     // <-- BP3: map supplier (called once)
        System.out.println("LinkedHashMap     -> " + ordered);
    }

    // A2 — duplicate keys blow up without a merge function
    static void a2_toMapDuplicateKey() {
        System.out.println("\n--- A2: toMap duplicate key ---");
        List<Person> dupes = Arrays.asList(
            new Person(1, "Alice",  "Eng", "Dev", 120_000, 30),
            new Person(1, "Alicia", "Eng", "Dev", 121_000, 31));   // same id!

        try {
            Map<Integer, String> m = dupes.stream()
                .collect(Collectors.toMap(Person::getId, Person::getName));  // <-- BP: throws from inside
            System.out.println(m);
        } catch (IllegalStateException e) {
            System.out.println("IllegalStateException: " + e.getMessage());
        }

        Map<Integer, String> safe = dupes.stream()
            .collect(Collectors.toMap(
                Person::getId, Person::getName,
                (a, b) -> a));                        // <-- BP: "keep first" merge fn IS called
        System.out.println("with merge fn     -> " + safe);
    }

    // A3 — groupingBy with downstream collectors
    static void a3_groupingBy() {
        System.out.println("\n--- A3: groupingBy + downstream ---");
        List<Person> people = people();

        Map<String, List<String>> namesByDept = people.stream()
            .collect(Collectors.groupingBy(
                Person::getDepartment,
                Collectors.mapping(Person::getName, Collectors.toList())));   // <-- BP
        System.out.println("namesByDept       -> " + namesByDept);

        Map<String, Long> countByDept = people.stream()
            .collect(Collectors.groupingBy(Person::getDepartment, Collectors.counting()));  // <-- BP
        System.out.println("countByDept       -> " + countByDept);

        Map<String, Double> avgSalaryByDept = people.stream()
            .collect(Collectors.groupingBy(Person::getDepartment,
                     Collectors.averagingDouble(Person::getSalary)));        // <-- BP
        System.out.println("avgSalaryByDept   -> " + avgSalaryByDept);

        Map<String, Integer> totalSalaryByDept = people.stream()
            .collect(Collectors.groupingBy(Person::getDepartment,
                     Collectors.summingInt(Person::getSalary)));            // <-- BP
        System.out.println("totalSalaryByDept -> " + totalSalaryByDept);

        Map<String, Map<String, List<Person>>> byDeptThenRole = people.stream()
            .collect(Collectors.groupingBy(Person::getDepartment,
                     Collectors.groupingBy(Person::getRole)));              // <-- BP (nested grouping)
        System.out.println("byDeptThenRole    -> " + byDeptThenRole);

        // order is NOT preserved by default -> use LinkedHashMap supplier
        Map<String, List<String>> ordered = people.stream()
            .collect(Collectors.groupingBy(
                Person::getDepartment,
                LinkedHashMap::new,                                          // <-- BP: supplier
                Collectors.mapping(Person::getName, Collectors.toList())));
        System.out.println("ordered grouping  -> " + ordered);
    }

    // A4 — partitioningBy always has both keys
    static void a4_partitioningBy() {
        System.out.println("\n--- A4: partitioningBy ---");
        List<Person> people = people();

        Map<Boolean, List<Person>> parts = people.stream()
            .collect(Collectors.partitioningBy(p -> p.getSalary() > 100_000)); // <-- BP
        System.out.println("high earners      -> " + parts.get(true));
        System.out.println("others            -> " + parts.get(false));
        System.out.println("keys present      -> " + parts.keySet());

        Map<Boolean, Long> counts = people.stream()
            .collect(Collectors.partitioningBy(
                p -> p.getSalary() > 100_000,
                Collectors.counting()));                                     // <-- BP
        System.out.println("counts            -> " + counts);
    }

    // A5 — joining
    static void a5_joining() {
        System.out.println("\n--- A5: joining ---");
        String s = people().stream()
            .map(Person::getName)
            .collect(Collectors.joining(", ", "[", "]"));                     // <-- BP
        System.out.println("joined            -> " + s);
    }

    // A6 — collectingAndThen
    static void a6_collectingAndThen() {
        System.out.println("\n--- A6: collectingAndThen ---");
        List<String> immutable = people().stream()
            .map(Person::getName)
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                Collections::unmodifiableList));                             // <-- BP: finisher runs here
        System.out.println("immutable         -> " + immutable + " (" + immutable.getClass().getSimpleName() + ")");
        try {
            immutable.add("nope");                                           // <-- BP: throws here
        } catch (UnsupportedOperationException e) {
            System.out.println("add() failed as expected: " + e.getClass().getSimpleName());
        }
    }

    // A7 — summarizingInt
    static void a7_summarizingInt() {
        System.out.println("\n--- A7: summarizingInt ---");
        IntSummaryStatistics stats = people().stream()
            .collect(Collectors.summarizingInt(Person::getAge));              // <-- BP
        System.out.println("count=" + stats.getCount() + " min=" + stats.getMin()
            + " max=" + stats.getMax() + " sum=" + stats.getSum() + " avg=" + stats.getAverage());
    }

    // A8 — custom collector (supplier / accumulator / combiner / finisher)
    static void a8_customCollector() {
        System.out.println("\n--- A8: custom Collector.of(...) ---");

        Collector<String, Set<String>, Set<String>> toImmutableSet = Collector.of(
            HashSet::new,                                                     // <-- BP: supplier
            Set::add,                                                         // <-- BP: accumulator
            (left, right) -> { left.addAll(right); return left; },            // combiner (parallel only)
            Collections::unmodifiableSet);                                    // <-- BP: finisher

        Set<String> names = Stream.of("Alice", "Bob", "Alice", "Eve")
            .collect(toImmutableSet);
        System.out.println("immutable set     -> " + names + " (" + names.getClass().getSimpleName() + ")");

        // combiner only fires for parallel streams — breakpoint it and switch this to .parallel()
        Set<String> parallel = Stream.of("A", "B", "C", "D", "E", "F").parallel()
            .collect(toImmutableSet);
        System.out.println("parallel result   -> " + parallel);
    }

    // A9 — what threads a parallel stream actually uses
    static void a9_parallelThreads() {
        System.out.println("\n--- A9: parallel stream thread names ---");
        List<String> trace = IntStream.rangeClosed(1, 8).parallel()
            .mapToObj(i -> {
                String t = Thread.currentThread().getName();                  // <-- BP (hit on many threads)
                return i + ":" + t;
            })
            .collect(Collectors.toList());      // toList() still preserves encounter order
        System.out.println("trace             -> " + trace);
    }

    /* ==================== PART B: CompletableFuture ==================== */

    // B1 — supplyAsync / runAsync
    static void b1_create() {
        System.out.println("\n--- B1: creating async tasks ---");
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("b1-pool"));
        try {
            CompletableFuture<String> supply = CompletableFuture.supplyAsync(() -> {
                log("supplyAsync body");                                  // <-- BP (worker thread)
                sleep(200);
                return "value";
            }, pool);

            CompletableFuture<Void> run = CompletableFuture.runAsync(
                () -> log("runAsync body"), pool);                        // <-- BP (worker thread)

            log("main did NOT block; supply.isDone()=" + supply.isDone()); // <-- BP (main thread)
            String v = supply.join();                                     // <-- BP: join() blocks main
            log("joined -> " + v);
            run.join();
        } finally {
            pool.shutdown();
        }
    }

    static CompletableFuture<String> loadUserAsync(int id, ExecutorService ex) {
        return CompletableFuture.supplyAsync(() -> {
            log("loadUserAsync(" + id + ") body");                        // <-- BP
            sleep(200);
            return "User{id=" + id + "}";
        }, ex);
    }

    // B2 — thenApply vs thenCompose
    static void b2_thenApplyVsThenCompose() {
        System.out.println("\n--- B2: thenApply vs thenCompose ---");
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("b2-pool"));
        try {
            CompletableFuture<Integer> length = CompletableFuture
                .supplyAsync(() -> "alice", pool)
                .thenApply(String::length);                               // <-- BP: T -> U
            log("thenApply  -> " + length.join());

            // WRONG on purpose: T -> CompletableFuture<U> with thenApply nests
            CompletableFuture<CompletableFuture<String>> nested = CompletableFuture
                .supplyAsync(() -> 42, pool)
                .thenApply(id -> loadUserAsync(id, pool));                // <-- BP: wrong shape
            log("nested     -> " + nested.getClass().getSimpleName()
                + " wrapping " + nested.join().getClass().getSimpleName());

            // RIGHT: thenCompose flattens
            CompletableFuture<String> flat = CompletableFuture
                .supplyAsync(() -> 42, pool)
                .thenCompose(id -> loadUserAsync(id, pool));              // <-- BP: flattens
            log("thenCompose-> " + flat.join());
        } finally {
            pool.shutdown();
        }
    }

    // B3 — thenCombine: two independent futures run in parallel
    static void b3_thenCombine() {
        System.out.println("\n--- B3: thenCombine ---");
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("b3-pool"));
        try {
            long t0 = System.currentTimeMillis();

            CompletableFuture<String> first = CompletableFuture.supplyAsync(() -> {
                log("loading first"); sleep(200); return "Alice";
            }, pool);
            CompletableFuture<String> last = CompletableFuture.supplyAsync(() -> {
                log("loading last");  sleep(200); return "Smith";
            }, pool);

            CompletableFuture<String> fullName =
                first.thenCombine(last, (a, b) -> a + " " + b);           // <-- BP: runs when BOTH done

            log("fullName   -> " + fullName.join()
                + "  (elapsed " + (System.currentTimeMillis() - t0)
                + " ms => ~200, not 400: they ran in parallel)");
        } finally {
            pool.shutdown();
        }
    }

    // B4 — allOf / anyOf
    static void b4_allOfAnyOf() {
        System.out.println("\n--- B4: allOf / anyOf ---");
        ExecutorService pool = Executors.newFixedThreadPool(4, namedFactory("b4-pool"));
        try {
            CompletableFuture<String> f1 = CompletableFuture.supplyAsync(() -> { sleep(300); return "A"; }, pool);
            CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> { sleep(200); return "B"; }, pool);
            CompletableFuture<String> f3 = CompletableFuture.supplyAsync(() -> { sleep(100); return "C"; }, pool);

            long t0 = System.currentTimeMillis();
            CompletableFuture<Void> all = CompletableFuture.allOf(f1, f2, f3);   // <-- BP
            all.join();                                                          // <-- BP: waits for slowest
            List<String> results = Stream.of(f1, f2, f3)
                .map(CompletableFuture::join)          // <-- BP: allOf gives Void, so join each one
                .collect(Collectors.toList());
            log("allOf      -> " + results + " after " + (System.currentTimeMillis() - t0) + " ms");

            // fresh futures for anyOf
            CompletableFuture<String> s1 = CompletableFuture.supplyAsync(() -> { sleep(300); return "slow"; },  pool);
            CompletableFuture<String> s2 = CompletableFuture.supplyAsync(() -> { sleep(100); return "fast"; },  pool);
            CompletableFuture<String> s3 = CompletableFuture.supplyAsync(() -> { sleep(200); return "medium";}, pool);

            Object winner = CompletableFuture.anyOf(s1, s2, s3).join();           // <-- BP
            log("anyOf      -> " + winner + "  (s2 is done=" + s2.isDone()
                + ", s1 still running=" + !s1.isDone() + ")");
        } finally {
            pool.shutdown();
        }
    }

    // B5 — exception handling: exceptionally / handle / whenComplete
    static void b5_exceptionHandling() {
        System.out.println("\n--- B5: exception handling ---");
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("b5-pool"));
        try {
            // 1) exceptionally — recover with a fallback
            CompletableFuture<String> failing = CompletableFuture.supplyAsync(() -> {
                log("about to throw");                                        // <-- BP
                throw new RuntimeException("boom");
            }, pool);

            CompletableFuture<String> recovered = failing.exceptionally(ex -> {
                log("exceptionally got " + ex.getClass().getSimpleName()
                    + " cause=" + (ex.getCause() == null ? "-" : ex.getCause().getClass().getSimpleName()));
                return "fallback";                                            // <-- BP
            });
            log("recovered  -> " + recovered.join());

            // 2) handle — sees both result and exception, may change the type
            CompletableFuture<Integer> handled = CompletableFuture
                .<String>supplyAsync(() -> { throw new RuntimeException("boom2"); }, pool)
                .handle((result, ex) -> {                                     // <-- BP
                    if (ex != null) return -1;
                    return result.length();
                });
            log("handled    -> " + handled.join());

            // 3) whenComplete — observes, does NOT swallow the failure
            CompletableFuture<String> observed = CompletableFuture
                .<String>supplyAsync(() -> { throw new RuntimeException("boom3"); }, pool)
                .whenComplete((res, ex) -> log("whenComplete res=" + res
                    + " ex=" + (ex == null ? "-" : ex.getClass().getSimpleName())));  // <-- BP
            try {
                observed.join();
            } catch (CompletionException e) {
                log("whenComplete did NOT swallow it: " + e.getCause().getMessage());
            }

            // 4) a failure skips every downstream non-recovering stage
            CompletableFuture<String> chain = CompletableFuture
                .<String>supplyAsync(() -> { throw new RuntimeException("boom4"); }, pool)
                .thenApply(s -> { log("NEVER runs"); return s + "1"; })       // <-- BP never hit
                .thenApply(s -> { log("NEVER runs either"); return s + "2"; })// <-- BP never hit
                .exceptionally(ex -> "recovered at the end");
            log("chain      -> " + chain.join());

            // NOTE: Java 8 has no orTimeout / completeOnTimeout (Java 9+).
            // Java 8 equivalent: future.get(2, TimeUnit.SECONDS) in a try/catch.
        } finally {
            pool.shutdown();
        }
    }

    // B6 — *Async variants and which thread the continuation runs on
    static void b6_asyncVariants() {
        System.out.println("\n--- B6: async variants / threads ---");
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("b6-pool"));
        try {
            CompletableFuture<String> done = CompletableFuture.completedFuture("done");

            // already-completed future + no Async => runs on the CALLING thread
            CompletableFuture<String> onCaller = done.thenApply(s -> {
                log("thenApply (no Async)");                                  // <-- BP: main thread
                return s + "!";
            });
            log("result     -> " + onCaller.join());

            // Async without executor => ForkJoinPool.commonPool()
            CompletableFuture<String> commonPool = done.thenApplyAsync(s -> {
                log("thenApplyAsync (common pool)");                          // <-- BP: ForkJoinPool.commonPool-worker-N
                return s + "?";
            });
            log("result     -> " + commonPool.join());

            // Async with our executor => predictable
            CompletableFuture<String> onCustomPool = done.thenApplyAsync(s -> {
                log("thenApplyAsync (custom pool)");                          // <-- BP: b6-pool-N
                return s + "#";
            }, pool);
            log("result     -> " + onCustomPool.join());
        } finally {
            pool.shutdown();
        }
    }

    static Order loadOrder(int orderId) {
        log("loadOrder(" + orderId + ")"); sleep(150);                        // <-- BP
        return new Order(orderId, 777);
    }
    static String loadCustomer(int customerId) {
        log("loadCustomer(" + customerId + ")"); sleep(150);                  // <-- BP
        return "Customer#" + customerId;
    }
    static String loadInventory(int orderId) {
        log("loadInventory(" + orderId + ")"); sleep(150);                    // <-- BP
        return "Inventory#" + orderId;
    }

    // B7 — full composition pipeline
    static void b7_pipeline() {
        System.out.println("\n--- B7: composition pipeline ---");
        ExecutorService executor = Executors.newFixedThreadPool(4, namedFactory("order-pool"));
        int orderId = 1001;
        long t0 = System.currentTimeMillis();

        try {
            CompletableFuture<OrderSummary> pipeline =
                CompletableFuture.supplyAsync(() -> loadOrder(orderId), executor)   // stage 1
                    .thenCompose(order -> CompletableFuture.supplyAsync(
                        () -> loadCustomer(order.customerId), executor))            // stage 2 (needs 1)
                    .thenCombine(
                        // NOTE: this supplyAsync is evaluated EAGERLY when the chain is
                        // built, so inventory load starts immediately, in parallel with 1+2.
                        CompletableFuture.supplyAsync(() -> loadInventory(orderId), executor),
                        (customer, inventory) -> new OrderSummary(customer, inventory)) // stage 3
                    .exceptionally(ex -> {
                        log("pipeline failed: " + ex);                          // <-- BP (only on failure)
                        return new OrderSummary("n/a", "n/a");
                    })
                    .whenComplete((summary, ex) -> {
                        log("whenComplete -> " + summary);                      // <-- BP
                    });

            log("final      -> " + pipeline.join()
                + "  (elapsed " + (System.currentTimeMillis() - t0) + " ms)");
        } finally {
            executor.shutdown();
            try { executor.awaitTermination(2, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
        }
    }

    /* ==================== main ==================== */

    public static void main(String[] args) throws Exception {
        System.out.println("### PART A: stream collectors ###");
        a1_toMap();
        a2_toMapDuplicateKey();
        a3_groupingBy();
        a4_partitioningBy();
        a5_joining();
        a6_collectingAndThen();
        a7_summarizingInt();
        a8_customCollector();
        a9_parallelThreads();

        System.out.println("\n### PART B: CompletableFuture ###");
        b1_create();
        b2_thenApplyVsThenCompose();
        b3_thenCombine();
        b4_allOfAnyOf();
        b5_exceptionHandling();
        b6_asyncVariants();
        b7_pipeline();

        System.out.println("\nDone. Pick one method at a time and step through it.");
    }
}