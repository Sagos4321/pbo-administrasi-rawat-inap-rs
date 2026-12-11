package interfaces;

import java.util.List;

// Kontrak operasi dasar yang harus dimiliki setiap controller data
public interface CrudOperation<T> {
    boolean tambah(T data);
    boolean ubah(T data);
    boolean hapus(int id);
    List<T> getAll();
}
