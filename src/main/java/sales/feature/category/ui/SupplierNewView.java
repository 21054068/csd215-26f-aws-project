
package sales.feature.supplier.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import sales.feature.base.validation.ValidationMessages;

import java.util.function.Consumer;

import sales.feature.supplier.validation.SupplierData;
import static sales.feature.base.ui.helpers.JavaFXUtils.addValidatedFieldToGrid;

/**
 * A 'namespace' for types and functions related to the
 * 'new supplier' view.
 */
public class SupplierNewView {

    /**
     * The data required by the 'new supplier' view.
     */
    public record ViewModel(
            String companyName,
            String contactName,
            String contactTitle,
            String phone,
            ValidationMessages messages,
            Consumer<SupplierData.Unvalidated> onSave
    ) {}

    public static Node createScene(ViewModel viewModel) {

        var grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        var companyNameTextField = new TextField(viewModel.companyName());
        addValidatedFieldToGrid("Company Name", companyNameTextField,
                grid, 0, viewModel.messages().get("companyName"));

        var contactNameTextField = new TextField(viewModel.contactName());
        addValidatedFieldToGrid("Contact Name", contactNameTextField,
                grid, 1, viewModel.messages().get("contactName"));

        var contactTitleTextField = new TextField(viewModel.contactTitle());
        addValidatedFieldToGrid("Contact Title", contactTitleTextField,
                grid, 2, viewModel.messages().get("contactTitle"));

        var phoneTextField = new TextField(viewModel.phone());
        addValidatedFieldToGrid("Phone Number", phoneTextField,
                grid, 3, viewModel.messages().get("phone"));

        var pane = new BorderPane();
        pane.setCenter(grid);

        var saveButton = new Button("Save");
        saveButton.setOnAction(_ ->
                viewModel.onSave().accept(new SupplierData.Unvalidated(
                        companyNameTextField.getText(),
                        contactNameTextField.getText(),
                        contactTitleTextField.getText(),
                        phoneTextField.getText()
                ))
        );

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox hbox = new HBox(spacer, saveButton);

        hbox.setPadding(new Insets(10));

        pane.setBottom(hbox);

        return pane;
    }
}
