
package sales.feature.product.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import sales.core.Category;
import sales.core.Supplier;
import sales.feature.base.validation.ValidationMessages;
import sales.feature.base.ui.helpers.JavaFXUtils;
import sales.feature.base.ui.helpers.NumberField;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import sales.feature.product.validation.ProductData;
import static sales.feature.base.ui.helpers.JavaFXUtils.addValidatedFieldToGrid;

/**
 * A 'namespace' class related to UI for editing products.
 */
public class ProductEditView {

    public record ViewModel(
            int productId,
            String productName,
            int categoryId,
            int supplierId,
            double price,
            int unitsInStock,
            boolean discontinued,
            List<Category> categoryChoices,
            List<Supplier> supplierChoices,
            ValidationMessages messages,
            BiConsumer<Integer, ProductData.Unvalidated> onUpdate,
            Consumer<Integer> onDelete
    ) {}

    public static Node createScene(ViewModel viewModel) {

        var grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        var idLabel = new Label("" + viewModel.productId());
        addValidatedFieldToGrid("ID", idLabel, grid, 0, null);

        var nameTextField = new TextField(viewModel.productName());
        addValidatedFieldToGrid("Name", nameTextField,
                grid, 1, viewModel.messages().get("name"));

        var categoryChoiceBox = JavaFXUtils.createChoiceBox(
                viewModel.categoryChoices(), Category::name);

        categoryChoiceBox.getSelectionModel().select(
                viewModel.categoryChoices().stream()
                        .filter(c -> c.id() == viewModel.categoryId())
                        .findFirst()
                        .orElse(null));

        addValidatedFieldToGrid("Category", categoryChoiceBox,
                grid, 2, viewModel.messages().get("categoryId"));

        var supplierChoiceBox = JavaFXUtils.createChoiceBox(
                viewModel.supplierChoices(), Supplier::companyName);

        supplierChoiceBox.getSelectionModel().select(
                viewModel.supplierChoices().stream()
                        .filter(s -> s.id() == viewModel.supplierId())
                        .findFirst()
                        .orElse(null));

        addValidatedFieldToGrid("Supplier", supplierChoiceBox,
                grid, 3, viewModel.messages().get("supplierId"));

        var priceTextField =
                new NumberField(viewModel.price(), false, 2);

        addValidatedFieldToGrid("Price", priceTextField,
                grid, 4, viewModel.messages().get("price"));

        var stockTextField =
                new NumberField(viewModel.unitsInStock(), false, 0);

        addValidatedFieldToGrid("Units In Stock", stockTextField,
                grid, 5, viewModel.messages().get("unitsInStock"));

        var discontinuedChoice = new CheckBox("");
        discontinuedChoice.setSelected(viewModel.discontinued());

        addValidatedFieldToGrid("Discontinued", discontinuedChoice,
                grid, 6, viewModel.messages().get("discontinued"));

        var pane = new BorderPane();
        pane.setCenter(grid);

        var saveButton = new Button("Update");
        saveButton.setId("update-button");

        saveButton.setOnAction(_ -> {
            var selectedCategory =
                    categoryChoiceBox.getSelectionModel().getSelectedItem();

            var selectedSupplier =
                    supplierChoiceBox.getSelectionModel().getSelectedItem();

            viewModel.onUpdate().accept(
                    viewModel.productId(),
                    new ProductData.Unvalidated(
                            nameTextField.getText(),
                            selectedCategory != null
                                    ? selectedCategory.id() : -1,
                            selectedSupplier != null
                                    ? selectedSupplier.id() : -1,
                            priceTextField.getValue(),
                            stockTextField.getIntValue(),
                            discontinuedChoice.isSelected()
                    )
            );
        });

        var deleteButton = new Button("Delete");
        deleteButton.setId("delete-button");

        deleteButton.setOnAction(_ ->
                viewModel.onDelete().accept(viewModel.productId()));

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox hbox = new HBox(deleteButton, spacer, saveButton);

        hbox.setPadding(new Insets(10));

        pane.setBottom(hbox);

        return pane;
    }
}
