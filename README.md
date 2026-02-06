TuneMyQuery - AI-Assisted SQL Query Optimization Advisor

Overview
This project is a backend prototype that analyzes SQL queries using deterministic rules and then leverages an LLM (Gemini) to generate explanations, suggestions, and optional optimized queries.

Unlike general-purpose AI tools, this system follows a hybrid architecture:
- Rule-based analysis is used to detect verified issues
- AI is used only for explanation and advisory suggestions, not decision-making

The goal is to demonstrate how LLMs can be safely and meaningfully integrated into backend systems.

Key Features
- Modular rule engine for SQL issue detection
- Independent rule implementations (single responsibility per rule)
- AI-assisted explanations and optimization suggestions
- Structured, machine-consumable output (JSON)
- Extensible architecture for adding new rules

Tech Stack
- Java
- Spring Boot
- Gemini LLM API
- Jackson (JSON parsing)

Rule Engine Design
- A common Rule interface defines the contract for all optimization rules
- Each rule implementation:
- Evaluates preconditions
- Detects a specific SQL issue
- Emits a structured issue (ruleId, severity, message)
- Examples of detected issues:
    - Missing LIMIT clause
    - Usage of SELECT *
    - Other rule-based SQL anti-patterns

This design follows SOLID principles and allows new rules to be added without modifying existing logic.

AI Integration
- AI is invoked only after rule-based validation
- Detected issues and query context are sent to the LLM
- The LLM:
   - Explains detected issues in human-readable form
   - Suggests improvements
   - Optionally generates an optimized SQL query
- AI responses are expected in structured JSON format and safely parsed

This system is advisory by design — AI suggestions are not automatically enforced.

Future Improvements
- Add more SQL optimization rules
- Schema-aware analysis
- Execution plan (EXPLAIN) integration
- UI for interactive query analysis
- CI/CD integration for automated query reviews

Project Status
This is a prototype / proof of concept focused on:
- Clean architecture
- Safe AI integration
- Explainability over automation

It is not intended to be a production-ready optimizer.
