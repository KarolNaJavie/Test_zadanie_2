package org.example;

import java.time.LocalDateTime;

public class ContainedString {
    private String tekst;
    private ContainedString link = null;
    private LocalDateTime dateTime;

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public ContainedString(String tekst) {
        this.tekst = tekst;
    }

    public String getTekst() {
        return tekst;
    }

    public void setTekst(String tekst) {
        this.tekst = tekst;
    }

    public ContainedString getLink() {
        return link;
    }

    public void setLink(ContainedString link) {
        this.link = link;
    }
}
