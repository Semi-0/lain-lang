# Let a goal choose a source file

Two files contribute hypotheses for the same name, `shift`.
[one.lain](one.lain) adds one and [ten.lain](ten.lain) adds ten.
[goal.lain](goal.lain) asks for a network that maps 5 to 15.

From the checkout run `lain run examples/file-premises/main.lain`. The
[entry](main.lain) installs the question before importing either candidate.

<!-- lain: project=examples/file-premises -->
```lain
(load-lain "lain:ddb")

(load-lain "goal.lain")

(define goal
  (accepts (ddb:choice shift)))

(define report
  (ddb:solve goal))

(|> report (slot 'premises) console:out)

(load-lain "one.lain")

(load-lain "ten.lain")

(|> (ddb:explain report) console:out)

(|> (tracer:high-level goal)
    (visualize)
    console:out)
```

The two listeners report the selected premise and the failed test.
Their order can vary.

```text
[[shift ten 1]]
shift=one | [false] expected true
```

The first choice produces 6 and fails the predicate. The second produces 15.
Both candidates run in separate child worlds. The solver publishes the
successful choice to the live network. The last line of the program draws
the [network](../rendered.md#choosing-a-source-file).
See also [the decision tree](../hypotheses/README.md#inspect-the-search-tree).
