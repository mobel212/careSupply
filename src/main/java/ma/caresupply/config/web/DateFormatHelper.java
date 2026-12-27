package ma.caresupply.config.web;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component("fmt")
public class DateFormatHelper {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DTS_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter D_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String instant(Instant value) {
        return value == null ? "-" : DT_FMT.format(value.atZone(ZoneId.systemDefault()));
    }

    public String instantSec(Instant value) {
        return value == null ? "-" : DTS_FMT.format(value.atZone(ZoneId.systemDefault()));
    }

    public String dateTime(LocalDateTime value) {
        return value == null ? "-" : DT_FMT.format(value);
    }

    public String date(LocalDate value) {
        return value == null ? "-" : D_FMT.format(value);
    }
}
