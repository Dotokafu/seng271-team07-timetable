// A broken scheduling rule and the message shown to the user.
public class Violation {
    private final Rule rule;
    private final String message;

    public Violation(Rule rule) {
        this(rule, rule.getMessage());
    }

    public Violation(Rule rule, String message) {
        this.rule = rule;
        this.message = message;
    }

    public Rule getRule() {
        return rule;
    }

    public String getMessage() {
        return message;
    }

    public boolean isHard() {
        return rule.isHard();
    }

    // Returns the text shown to the user, e.g. "Instructor is unavailable at this time (HC-07)"
    @Override
    public String toString() {
        return message + " (" + rule.getCode() + ")";
    }
}
