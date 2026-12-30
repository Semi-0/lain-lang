# Which definitions make 41?

Starting at 5, choose one definition each for `a`, `b`, and `c` so that
`(c (b (a 5)))` equals 41. Each definition has its own premise name.
Heuristic’s situation-based DDB solver tries choices in child situations,
keeps their evidence, and reports which choices justified a failed requirement.

From the public checkout, start this project's REPL with Java 21 and Clojure CLI.
The first launch fetches the pinned preview runtime and research dependencies.

```bash
cd examples/hypotheses
clojure -M:repl
```

Paste the following into the running terminal. `ddb:solve` takes the
definitions and requirements in a single quoted vector. The quote passes
the forms to the solver before the REPL evaluates the definitions. Repeated
names declare alternatives with the same fixed arity and distinct premises.

The solver returns the selected premises in first-declaration order. To
choose a different order or a subset, pass a second quoted vector of names,
such as `'[c a]`. Each selected callable carries its decision’s TTMS
support through the chain.

```lain
(define report
  (ddb:solve
    '[(define a
        ((hypo-net 'plus-one) [x]
          (+ x 1)))

      (define a
        ((hypo-net 'plus-ten) [x]
          (+ x 10)))

      (define b
        ((hypo-net 'double) [x]
          (* x 2)))

      (define b
        ((hypo-net 'triple) [x]
          (* x 3)))

      (define c
        ((hypo-net 'minus-one) [x]
          (- x 1)))

      (define c
        ((hypo-net 'minus-four) [x]
          (- x 4)))

      (require (= (c (b (a 5))) 41))]))

(|> (data:get report 'answers) console:out)

(|> (ddb:explain report) console:out)
```

The console prints the answer and seven checked conflicts.

```text
[[plus-ten triple minus-four]]
a=plus-one, b=double, c=minus-one | (= (c (b (a 5))) 41) => false with [11 41]
a=plus-one, b=double, c=minus-four | (= (c (b (a 5))) 41) => false with [8 41]
a=plus-one, b=triple, c=minus-one | (= (c (b (a 5))) 41) => false with [17 41]
a=plus-one, b=triple, c=minus-four | (= (c (b (a 5))) 41) => false with [14 41]
a=plus-ten, b=double, c=minus-one | (= (c (b (a 5))) 41) => false with [29 41]
a=plus-ten, b=double, c=minus-four | (= (c (b (a 5))) 41) => false with [26 41]
a=plus-ten, b=triple, c=minus-one | (= (c (b (a 5))) 41) => false with [44 41]
```

For the winning chain, `plus-ten` makes 15, `triple` makes 45 and
`minus-four` makes 41. Change the requirement to 99 and submit the edited
question under a fresh binding to see an unsatisfiable result.

`(data:get report 'conflicts)` returns structured records for further
computation. Each holds the requirement, its observed result and its named
decision premises. For a binary comparison it also holds both operand
values from that situation. One failure can rule out several combinations
when a later choice has no bearing on the failed requirement. The stored
rows describe failures the solver actually observed.

## Draw the report network

With the [renderer on PATH](../../docs/reference/inspection.md#load-a-visualization-helper),
paste the last form from the example. This draws the terminal dataflow around
`report`. The branch-local decisions can be inspected through its conflict records.

```lain
(|> (tracer:high-level report)
    (visualize)
    console:out)
```

```text
                                           +------------+
                                           | console:ou |
                                     +····>|     t      |
                                     |     +------------+
                                     |
                                     |
                                     |
 +----------+          +------------+|
 | 'answers |          | ddb:explai ||
 +----------+          |     n      ||
       |               +------------+
       |                      ^
       |                      |
       v                      |
 +----------+                 |
 | data:get |<··········+     |
 +----------+           |     |
       |                |     |
       |                |     |
       |                |     |
       |                |+--------+        +-----------+
       |                || report |<·······| ddb:solve |
       |                 +--------+        +-----------+
       |                                         <+
       |                                          |
       v                                          |
+------------+                                    |
| console:ou |                                    |
|     t      |                                    |
+------------+                                    |
                                                  |
                                                  |
                                                  |
                                              +------+
                                              | cell |
                                              +------+
```

To load all these forms and keep the prompt open, run `clojure -M:repl repl main.lain`
in this directory. The [entry file](main.lain) uses the project-local
[session extension](search.clj). Each query starts from a prepared research
session with its own standard bindings. Pass the complete question as data.

## Solver benchmark

Five measured runs after one warm-up per case on Linux ARM64 with Java 21
and two JVM processors. Each timing includes compiling the question, solving
it and collecting conflict evidence in a prepared research session.

| Goal | Answers | Tells | Recoveries | Median |
| --- | ---: | ---: | ---: | ---: |
| Full chain equals 41 | 1 | 14 | 7 | 2.813 s |
| Full chain equals 99 | 0 | 14 | 8 | 2.669 s |
| Only the first stage equals 6 | 4 | 8 | 1 | 1.808 s |

The first-stage check skipped the remaining two levels when the first premise
failed. Run the same benchmark from this directory.

```bash
clojure -J-Xmx1300m -J-XX:ActiveProcessorCount=2 -M -m benchmarks.hypotheses 5
```

[Benchmark conditions and controls](https://github.com/Semi-0/heuristic/blob/d9a3326fcafdf4d06b9fe4e9b27b9564f260cc11/docs/2026-12-30-hypotheses.md)
