package pbo.dimsum.model;

public abstract class Entitas {

    protected int id;
    protected String nama;

    public Entitas() {
    }

    public Entitas(int id, String nama) {
        this.id = id;
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama != null && !nama.isBlank()) {
            this.nama = nama;
        }
    }

    public abstract String getInfoRingkas();
}
