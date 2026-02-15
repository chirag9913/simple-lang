# SimpleLang 🚀

A powerful, natural-language inspired programming language built with Java. SimpleLang is designed to be the "Easiest-to-Read" language, featuring word-based logic and native support for advanced math and collections.

## ✨ Key Features
- **Natural Math**: Use `plus`, `minus`, `times`, `divide`, and `mod` instead of symbols.
- **Word Logic**: Natural `and`, `or`, and `not` operators.
- **Modern Syntax**: supports both standard `func { ... }` and shorthand arrow `=>` syntax.
- **Advanced Collections**: Built-in support for Dictionaries (Maps) and List slicing.
- **Array Comprehensions**: Python-style list generation: `[x times x for x in list]`.
- **Object-Oriented**: Dot notation for property access: `user.name = "Chirag"`.
- **Standard Library**: Built-in functions for Files, Math, and Strings.
- **REPL**: Interactive shell for instant code execution.

## 🚀 Getting Started
1. Compile the project:
   ```bash
   javac -encoding UTF-8 Main.java lexer/*.java parser/*.java token/*.java ast/*.java interpreter/*.java runtime/*.java
   ```
2. Run the Mega-Test:
   ```bash
   java Main
   ```
3. Start the REPL:
   ```bash
   java REPL
   ```

## 📚 Example Code
```simplelang
let scores = [85, 92, 78, 95, 88]
let highScores = [s for s in scores if s > 90]
print "High Scores: " + highScores

func greet(name) => "Hello, " + name
print greet("Chirag")
```
