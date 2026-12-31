# Let a goal choose a source file

Two files export a network named `shift`. One adds 1 and the other adds 10.
The goal asks for a procedure that maps 5 to 15. With Java 21 and Clojure
CLI, run this from the public checkout. The project pins the research runtime.

```bash
cd examples/file-premises
clojure -M run.clj
```

```text
{:status :completed, :choice 2, :support-count 3}
```

Choice 1 selects [one.lain](one.lain) and gives 6. Choice 2 selects
[ten.lain](ten.lain) and gives 15. The session receipt contains the selected
candidate and three support entries. The small [runner](run.clj) prints their count.

[main.lain](main.lain) loads both files and [the goal](goal.lain) under
separate names. It evaluates this [search expression](search.lain).

<!-- lain: runner=amb -->
```lain
(let-cell [repairs decision]
  (define choice
    (amb (list 1 2) repairs decision))

  (define shift
    (if (= choice 1) one/shift ten/shift))

  (define accepted
    (goal/accepts shift))

  (-> (backtrack (list decision)
                 (learn (require accepted) (list decision)))
      repairs)

  (switch choice accepted))
```

`amb` supplies the candidate. When the goal fails, `require` captures the
failure, `learn` identifies the participating decision, and `backtrack` feeds the
repair into `amb`. The final `switch` publishes a choice when its procedure
satisfies the goal.

For the situation-based solver's branch-by-branch trace, see the
[chained hypothetical networks](../hypotheses/README.md#inspect-the-search-tree).
