package csc207.g2.adapters;

/**
 * Tracks the active view name so the root view container can switch screens when state changes.
 */
public class ViewManagerModel extends ViewModel<String> {

    public ViewManagerModel() {
        super("view");
        setState("");
    }
}
