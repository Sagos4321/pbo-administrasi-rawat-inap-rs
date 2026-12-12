
package thread;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

public class ProsesBackground {

    public static void jalankan(
            Callable<Boolean> tugas,
            Consumer<Boolean> saatSukses,
            Consumer<Exception> saatGagal) {

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return tugas.call();
            }

            @Override
            protected void done() {
                try {
                    Boolean hasil = get();
                    saatSukses.accept(hasil);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    saatGagal.accept(e);

                } catch (ExecutionException e) {
                    saatGagal.accept(new Exception(e.getCause()));
                }
            }
        };

        worker.execute();
    }
}
