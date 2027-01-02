package calcus;

/**
 * Thin CLI entry point delegating to {@link Cli}.
 */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.exit(Cli.run(args));
    }
}
