---
name: clean-code
description: Best practices and guidelines for writing clean, readable, maintainable, and testable code based on Robert C. Martin's (Uncle Bob) "Clean Code" principles. Covers meaningful names, small single-responsibility functions, informative comments, clean formatting, object and data structure separation, robust error handling, small cohesive classes, systems architecture, unit testing (F.I.R.S.T.), and code smells & heuristics adapted for Kotlin and Android development.
---

# Clean Code Principles (Uncle Bob)

This skill provides architectural guidelines and coding standards inspired by Robert C. Martin's *Clean Code* and *Clean Architecture*, tailored specifically for Kotlin, Jetpack Compose, and modern Android development.

## 1. Meaningful Names
* **Intention-Revealing:** Names should reveal intent. If a variable, function, or class requires a comment to explain what it does, the name is a failure.
  * *Bad:* `val d = 2 // elapsed time in days`
  * *Good:* `val elapsedTimeInDays = 2`
* **Avoid Disinformation:** Do not refer to a grouping of accounts as an `accountList` unless it's literally a `List`. Use `accounts` or `accountGroup`.
* **Meaningful Distinctions:** Avoid number-series naming (`a1`, `a2`, `a3`) or noise words (`Info`, `Data`, `Object`).
* **Use Pronounceable and Searchable Names:** Use names that can be discussed easily and searched across the codebase.
* **Class Names:** Classes and objects should have noun or noun-phrase names (e.g., `Customer`, `WikiPage`, `Account`, `AddressParser`). Avoid manager, processor, data in class names when possible.
* **Method Names:** Methods should have verb or verb-phrase names (e.g., `postPayment`, `deletePage`, `save`). Accessors, mutators, and predicates should be named for their value and prefixed with `get`, `set`, and `is`.

## 2. Functions
* **Small:** Functions should be small. Ideally 20 lines or fewer.
* **Do One Thing:** Functions should do one thing. They should do it well. They should do it only that.
* **One Level of Abstraction per Function:** Statements within a function should all be at the same level of abstraction (e.g., mixing high-level UI rendering with low-level database queries in the same function violates this).
* **Use Descriptive Names:** A long descriptive name is better than a short enigmatic name or a long descriptive comment.
* **Function Arguments:**
  * Ideal number of arguments is zero (niladic).
  * One argument (monadic) or two (dyadic) are acceptable.
  * Avoid three (triadic) or more arguments (polyadic) unless very special circumstances warrant. Use data classes or parameter objects.
* **Have No Side Effects:** Functions should not secretly mutate state or global variables.
* **Command-Query Separation:** Functions should either do something (command) or answer something (query), never both.

## 3. Comments
* **Comments Do Not Make Up for Bad Code:** "Don't comment bad code—rewrite it." (Brian Kernighan and P. J. Plauger).
* **Explain Yourself in Code:** Whenever possible, explain the intent via a well-named function or variable rather than a comment.
* **Good Comments:**
  * Legal comments (copyrights).
  * Informative comments (explanation of return value, regex explanation).
  * Explanation of intent or warning of consequences.
  * TODO comments for future work.
* **Bad Comments:**
  * Mumbling (journal comments, redundant comments stating the obvious).
  * Misleading comments.
  * Mandated comments (every function must have Javadoc).
  * Journal comments or commented-out code (delete dead code, version control remembers).

## 4. Formatting
* **Vertical Openness:** Separate concepts with blank lines. Each blank line is a visual cue identifying new, separate concepts.
* **Vertical Density:** Lines of code that are tightly related should appear vertically close to each other.
* **Vertical Distance:**
  * **Variable Declarations:** Declare variables close to their usage.
  * **Dependent Functions:** If one function calls another, they should be vertically close, and the caller should be above the callee.
* **Horizontal Formatting:** Keep lines short (ideally under 100-120 characters). Use horizontal whitespace to associate strongly related things and disassociate weakly related things (e.g., `val total = price * quantity + tax`).

## 5. Objects and Data Structures
* **Data Abstraction:** Hide implementation behind abstractions, allowing clients to manipulate the abstract essence of data without knowing its implementation.
* **Data/Object Anti-Symmetry:**
  * Objects hide their data behind abstractions and expose functions that operate on that data.
  * Data structures expose their data and have no meaningful functions.
* **The Law of Demeter:** A module should not know about the innards of the objects it manipulates. A method `f` of class `C` should only call methods of:
  * `C` itself.
  * An object created by `f`.
  * An object passed as an argument to `f`.
  * An object held in an instance variable of `C`.
  * *Avoid chain calls* like `ctxt.Options.GetScratchDir().AbsolutePath()`.

## 6. Error Handling
* **Use Exceptions Rather Than Return Codes:** Return codes clutter caller logic with error checking.
* **Write Your Try-Catch-Finally Statement First:** Define the scope and expected outcomes.
* **Use Unchecked Exceptions:** Checked exceptions violate open/closed principle in large systems.
* **Provide Context with Exceptions:** Create informative error messages along with stack traces.
* **Define Exception Classes in Terms of a Caller's Needs:** Wrap third-party API exceptions to decouple and simplify error handling.
* **Define the Normal Flow:** Use the Special Case Pattern (e.g., return empty list or default object instead of `null` or throwing `NoSuchElementException`).
* **Don't Return Null:** Avoid returning `null` from functions; return collections of size 0, `Optional`, or default objects.
* **Don't Pass Null:** Avoid passing `null` into method arguments unless explicitly designed for it.

## 7. Classes
* **Small:** The first rule of classes is that they should be small. Measure class size by responsibility, not lines of code.
* **Single Responsibility Principle (SRP):** A class or module should have one, and only one, reason to change.
* **Cohesion:** Classes should have a small number of instance variables. Each method of a class should manipulate one or more of those variables.
* **Organizing for Change:** Open/Closed Principle (OCP)—classes should be open for extension but closed for modification. Isolate changes using interfaces and abstract classes.

## 8. Unit Tests (F.I.R.S.T.)
* **The Three Laws of TDD:**
  1. You may not write production code until you have written a failing unit test.
  2. You may not write more of a unit test than is sufficient to fail (not compiling is failing).
  3. You may not write more production code than is sufficient to pass the currently failing test.
* **Keeping Tests Clean:** Test code is just as important as production code. It requires legibility, simplicity, and maintainability.
* **F.I.R.S.T. Principles:**
  * **Fast:** Tests should run quickly.
  * **Independent:** Tests should not depend on each other.
  * **Repeatable:** Tests should be runnable in any environment.
  * **Self-Validating:** Tests should have a boolean output (pass/fail).
  * **Timely:** Tests must be written just before production code.

## 9. Code Smells & Heuristics in Kotlin/Android
* **Duplication:** DRY (Don't Repeat Yourself). Extract common logic into helper functions or base classes.
* **Dead Code:** Remove unused functions, variables, and commented-out code.
* **Feature Envy:** A method of one class is more interested in another class than its own.
* **Long Parameter List:** Replace with data classes or builder patterns.
* **Inappropriate Static:** Use instance methods unless state is strictly global/utility.
* **Magic Numbers:** Replace magic numbers and strings with named constants or enums.
