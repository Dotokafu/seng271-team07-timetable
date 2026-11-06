// A broken scheduling rule: its code, the message shown to the user and whether it is a hard rule.
public class Violation {
    private final String code;
    private final String message;
    private final boolean hard;

    public Violation(String code, String message, boolean hard) {
        this.code = code;
        this.message = message;
        this.hard = hard;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public boolean isHard() {
        return hard;
    }

}
