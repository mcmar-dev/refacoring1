package theater;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

/**
 * This class generates a statement for a given invoice of performances.
 */
public class StatementPrinter {
    private final Invoice invoice;
    private final Map<String, Play> plays;

    public StatementPrinter(Invoice invoice, Map<String, Play> plays) {
        this.invoice = invoice;
        this.plays = plays;
    }

    /**
     * Returns a formatted statement of the invoice associated with this printer.
     * @return the formatted statement
     * @throws RuntimeException if one of the play types is not known
     */
    public String statement() {
        final StringBuilder result = new StringBuilder(
                "Statement for " + invoice.getCustomer() + System.lineSeparator()
        );

        for (Performance p : invoice.getPerformances()) {

            // print line for this order
            result.append(String.format("  %s: %s (%s seats)%n", getPlay(p).getName(),
                    usd(getAmount(p)), p.getAudience()));
        }
        result.append(String.format(
                "Amount owed is %s%n",
                usd(getTotalAmount())));
        result.append(String.format("You earned %s credits%n", getTotalVolumeCredits()));
        return result.toString();
    }

    /**
     * Formats a monetary amount in US dollars from an integer amount of cents.
     * @param amountInCents the amount expressed in cents
     * @return the amount formatted as a currency string in Locale.US
     */
    private String usd(int amountInCents) {
        return NumberFormat.getCurrencyInstance(Locale.US)
                .format(amountInCents / (double) Constants.PERCENT_FACTOR);
    }

    private int getAmount(Performance performance) {
        final Play play = getPlay(performance);
        int result;
        switch (play.getType()) {
            case Constants.TYPE_TRAGEDY:
                result = Constants.TRAGEDY_BASE_AMOUNT;
                if (performance.getAudience() > Constants.TRAGEDY_AUDIENCE_THRESHOLD) {
                    result += Constants.TRAGEDY_OVER_BASE_CAPACITY_PER_PERSON
                            * (performance.getAudience() - Constants.TRAGEDY_AUDIENCE_THRESHOLD);
                }
                break;
            case Constants.TYPE_COMEDY:
                result = Constants.COMEDY_BASE_AMOUNT;
                if (performance.getAudience() > Constants.COMEDY_AUDIENCE_THRESHOLD) {
                    result += Constants.COMEDY_OVER_BASE_CAPACITY_AMOUNT
                            + (Constants.COMEDY_OVER_BASE_CAPACITY_PER_PERSON
                            * (performance.getAudience() - Constants.COMEDY_AUDIENCE_THRESHOLD));
                }
                result += Constants.COMEDY_AMOUNT_PER_AUDIENCE * performance.getAudience();
                break;
            case Constants.TYPE_HISTORY:
                result = Constants.HISTORY_BASE_AMOUNT;
                if (performance.getAudience() > Constants.HISTORY_AUDIENCE_THRESHOLD) {
                    result += Constants.HISTORY_OVER_BASE_CAPACITY_PER_PERSON
                            * (performance.getAudience() - Constants.HISTORY_AUDIENCE_THRESHOLD);
                }
                break;
            case Constants.TYPE_PASTORAL:
                result = Constants.PASTORAL_BASE_AMOUNT;
                if (performance.getAudience() > Constants.PASTORAL_AUDIENCE_THRESHOLD) {
                    result += Constants.PASTORAL_OVER_BASE_CAPACITY_PER_PERSON
                            * (performance.getAudience() - Constants.PASTORAL_AUDIENCE_THRESHOLD);
                }
                break;
            default:
                throw new RuntimeException(String.format("unknown type: %s", play.getType()));
        }
        return result;
    }

    private Play getPlay(Performance performance) {
        return plays.get(performance.getPlayID());
    }

    private int getVolumeCredits(Performance performance) {
        int credits = baseVolumeCredits(getPlay(performance), performance);
        // add extra credit for every five comedy attendees
        if (Constants.TYPE_COMEDY.equals(getPlay(performance).getType())) {
            credits += performance.getAudience() / Constants.COMEDY_EXTRA_VOLUME_FACTOR;
        }
        // add extra credit for pastoral attendees (half the audience)
        if (Constants.TYPE_PASTORAL.equals(getPlay(performance).getType())) {
            credits += performance.getAudience() / Constants.HALF_DIVISOR;
        }
        return credits;
    }

    private int getTotalVolumeCredits() {
        int total = 0;
        for (Performance p : invoice.getPerformances()) {
            total += getVolumeCredits(p);
        }
        return total;
    }

    private int getTotalAmount() {
        int total = 0;
        for (Performance p : invoice.getPerformances()) {
            total += getAmount(p);
        }
        return total;
    }

    private int baseVolumeCredits(Play play, Performance performance) {
        final int result;
        switch (play.getType()) {
            case Constants.TYPE_HISTORY:
                result = Math.max(performance.getAudience() - Constants.HISTORY_VOLUME_CREDIT_THRESHOLD, 0);
                break;
            case Constants.TYPE_PASTORAL:
                result = Math.max(performance.getAudience() - Constants.PASTORAL_VOLUME_CREDIT_THRESHOLD, 0);
                break;
            default:
                result = Math.max(performance.getAudience() - Constants.BASE_VOLUME_CREDIT_THRESHOLD, 0);
                break;
        }
        return result;
    }
}
