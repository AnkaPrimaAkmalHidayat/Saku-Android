package id.ankaprima.saku;

public final class NoteTest {
    static int checks;
    static void check(boolean ok, String name) {
        if(!ok) throw new AssertionError(name);
        checks++;
    }
    public static void main(String[] args) {
        Note memo = new Note();
        check(memo.empty(), "catatan kosong");
        memo.body = "   \n  \t ";
        check(memo.empty(), "spasi saja");
        memo.body = "Kopi pagi\nBeli biji Toraja ☕";
        check(memo.label().equals("Kopi pagi"), "judul otomatis");
        check(memo.preview().equals("Beli biji Toraja ☕"), "pratinjau");
        check(memo.matches("  TORAJA "), "cari tanpa membedakan kapital");
        check(!memo.matches("roti"), "cari tanpa hasil");
        Note copy = new Note();
        copy.decode(memo.encode());
        check(copy.body.equals(memo.body), "simpan dan baca teks Unicode");
        memo.title="Besok";
        check(memo.shareText().equals("Besok\n\n"+memo.body), "berbagi teks");
        check(memo.matches("besok"), "cari judul");
        Note list = new Note();
        list.list = true;
        list.items.add(new Note.Item("  ",true));
        check(list.empty(), "abaikan baris kosong");
        list.title="Belanja";
        list.items.add(new Note.Item("1 kg beras",false));
        list.items.add(new Note.Item("0,5 kg jeruk",true));
        list.items.add(new Note.Item("teh\nhijau",false));
        Note read = new Note();
        read.list = true;
        read.decode(list.encode());
        check(read.items.size()==3, "jumlah item");
        check(read.items.get(0).text.equals("1 kg beras")&&!read.items.get(0).done,"angka di awal");
        check(read.items.get(1).done, "status centang");
        check(read.items.get(2).text.equals("teh hijau"), "baris baru dari tempel");
        check(read.matches("JERUK"), "cari isi daftar");
        check(read.shareText().equals("☐ 1 kg beras\n☑ 0,5 kg jeruk\n☐ teh hijau"), "berbagi daftar");
        check(read.encode().equals(list.encode()), "format stabil");
        System.out.println(checks+" pemeriksaan berhasil.");
    }
}
