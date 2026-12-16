package ua.kpi.comsys.vthreads;

/** Збій оціночного агентства: без усіх трьох відповідей рішення не приймається. */
public class ScoringException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ScoringException(String message, Throwable cause) {
        super(message, cause);
    }
}
