package com.timescape.ui;

import com.google.gson.Gson;
import com.timescape.item.ItemCatalog;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class TimeScapePanelTest {
    @Test
    public void confinesScrollingToCatalogResults() {
        TimeScapePanel panel = new TimeScapePanel(
                mode -> {
                },
                () -> {
                },
                ItemCatalog.load(new Gson()),
                null,
                itemId -> {
                });

        assertSame(panel, panel.getWrappedPanel());

        List<JScrollPane> scrollPanes = findComponents(panel, JScrollPane.class);
        assertEquals(1, scrollPanes.size());

        JScrollPane catalogScrollPane = scrollPanes.get(0);
        assertEquals(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER,
                catalogScrollPane.getHorizontalScrollBarPolicy());
        assertTrue(catalogScrollPane.getViewport().getView() instanceof Scrollable);
        assertTrue(((Scrollable) catalogScrollPane.getViewport().getView()).getScrollableTracksViewportWidth());

        JTextField searchField = findComponents(panel, JTextField.class).get(0);
        assertFalse(isDescendantOf(searchField, catalogScrollPane));
    }

    @Test
    public void resetsCatalogScrollPositionAfterSearchChanges() throws Exception {
        TimeScapePanel panel = new TimeScapePanel(
                mode -> {
                },
                () -> {
                },
                ItemCatalog.load(new Gson()),
                null,
                itemId -> {
                });
        JScrollPane catalogScrollPane = findComponents(panel, JScrollPane.class).get(0);
        JTextField searchField = findComponents(panel, JTextField.class).get(0);
        JButton catalogButton = findComponents(panel, JButton.class).stream()
                .filter(button -> "Item catalog".equals(button.getText()))
                .findFirst()
                .orElseThrow(AssertionError::new);

        SwingUtilities.invokeAndWait(catalogButton::doClick);
        SwingUtilities.invokeAndWait(() -> searchField.setText("pickaxes"));
        SwingUtilities.invokeAndWait(() -> {
        });
        SwingUtilities.invokeAndWait(() -> {
            catalogScrollPane.getViewport().setViewPosition(new Point(0, 100));
            try {
                searchField.getDocument().remove(searchField.getDocument().getLength() - 1, 1);
            } catch (BadLocationException exception) {
                throw new AssertionError(exception);
            }
        });
        SwingUtilities.invokeAndWait(() -> {
        });

        assertEquals(new Point(0, 0), catalogScrollPane.getViewport().getViewPosition());
    }

    private static boolean isDescendantOf(Component component, Container ancestor) {
        for (Container parent = component.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == ancestor) {
                return true;
            }
        }
        return false;
    }

    private static <T extends Component> List<T> findComponents(Container root, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) {
                matches.add(type.cast(component));
            }
            if (component instanceof Container) {
                matches.addAll(findComponents((Container) component, type));
            }
        }
        return matches;
    }
}