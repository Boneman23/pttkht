package boundary;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Tiện ích lắng nghe thay đổi văn bản gọn nhẹ cho Swing JTextField.
 */
@FunctionalInterface
public interface SimpleDocumentListener extends DocumentListener {
    void update(DocumentEvent e);

    @Override
    default void insertUpdate(DocumentEvent e) {
        update(e);
    }

    @Override
    default void removeUpdate(DocumentEvent e) {
        update(e);
    }

    @Override
    default void changedUpdate(DocumentEvent e) {
        update(e);
    }
}
