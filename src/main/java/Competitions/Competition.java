package Competitions;

import DelfinenSwimTypes.Discipline;

import java.time.LocalDate;

public class Competition {
    private String name;
    private LocalDate date;
    private Discipline discipline;
    private int placement;
    private int time;

    public Competition(String name, LocalDate date, Discipline discipline, int placement, int time) {
        this.name = name;
        this.date = date;
        this.discipline = discipline;
        this.placement = placement;
        this.time = time;
    }

    public String getName() { return name; }

    public LocalDate getDate() { return date; }

    public Discipline getDiscipline() { return discipline; }

    public int getPlacement() { return placement; }

    public int getTime() { return time; }

    @Override
    public String toString() {
        return "Stævne: " + name +
                "Dato: " + date +
                "Disciplin: " + discipline +
                "Placering: " + placement +
                "Tid: " + time;
    }
}
