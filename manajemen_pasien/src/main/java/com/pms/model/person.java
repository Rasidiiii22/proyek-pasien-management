package com.pms.model;

public abstract class person implements Entity {
    private final Integer id;
    private final String nama;

    protected person(Integer id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public abstract String get_info();
}
