package ru.example.restaurant.presentation.component;

import javax.swing.AbstractButton;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Выполняет обращения к БД в фоне и возвращает обновление интерфейсу на EDT. */
public final class UiTaskRunner {
    private UiTaskRunner() { }

    public static <T> void run(Component owner, AbstractButton[] controls,
                               Callable<T> work, Consumer<T> onSuccess) {
        boolean[] wasEnabled = new boolean[controls.length];
        for (int i = 0; i < controls.length; i++) {
            wasEnabled[i] = controls[i].isEnabled();
            controls[i].setEnabled(false);
        }
        Cursor previousCursor = owner.getCursor();
        owner.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                for (int i = 0; i < controls.length; i++) controls[i].setEnabled(wasEnabled[i]);
                owner.setCursor(previousCursor);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showError(owner, "Операция была прервана.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showError(owner, cause.getMessage() == null ? "Не удалось выполнить операцию." : cause.getMessage());
                }
            }
        }.execute();
    }

    public static void runAction(Component owner, AbstractButton[] controls,
                                 Runnable work, Runnable onSuccess) {
        run(owner, controls, () -> { work.run(); return null; }, ignored -> onSuccess.run());
    }

    public static void showError(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
