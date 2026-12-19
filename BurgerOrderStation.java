import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BurgerOrderStation extends Application {

    static class Ingredient {
        private final String name;
        private final double price;
        private final int calories;
        private final String category;
        private final boolean required;

        Ingredient(String name, double price, int calories, String category, boolean required) {
            this.name = name;
            this.price = price;
            this.calories = calories;
            this.category = category;
            this.required = required;
        }

        public String getName() {
        	return name;
        }
        
        public double getPrice() {
        	return price;
        }
        
        public int getCalories() {
        	return calories;
        }
        
        public String getCategory() {
        	return category;
        }
        
        public boolean isRequired() {
        	return required;
        }
        
        @Override
        public String toString() {
            return name + " (" + category + ") - $" + price + ", " + calories + " kcal" + (required ? " [Required]" : "");
        }
    }

    static class Burger {
        private final String burgerName;
        private final List<Ingredient> ingredients = new ArrayList<>();

        Burger(String burgerName, List<Ingredient> startItems) {
            this.burgerName = burgerName;
            ingredients.addAll(startItems);
        }

        String getBurgerName() {
        	return burgerName;
        }

        List<Ingredient> getIngredients() {
            return Collections.unmodifiableList(ingredients);
        }

        boolean containsByName(Ingredient target) {
            for (Ingredient i : ingredients) {
                if (i.getName().equalsIgnoreCase(target.getName())) {
                    return true;
                }
            }
            return false;
        }

        String addIngredient(Ingredient item) {
            if (item == null) return "Please select an ingredient to add";
            if (containsByName(item)) return item.getName() + " is already in the burger";
            ingredients.add(item);
            return "Added " + item.getName();
        }

        String removeIngredient(Ingredient item) {
            if (item == null) return "Please select an ingredient to remove";
            if (item.isRequired()) return item.getName() + " is required and cannot be removed";
            boolean ok = ingredients.removeIf(i -> i.getName().equalsIgnoreCase(item.getName()));
            return ok ? "Removed " + item.getName() : "Ingredient not found";
        }

        double getUnitPrice() {
            double sum = 0;
            for (Ingredient i : ingredients) sum += i.getPrice();
            return sum;
        }

        int getUnitCalories() {
            int sum = 0;
            for (Ingredient i : ingredients) sum += i.getCalories();
            return sum;
        }
    }

    static Burger createBurger(String type) {
        Ingredient bun = new Ingredient("Burger Bun", 1.2, 150, "Bun", true);
        List<Ingredient> list = new ArrayList<>();
        list.add(bun);

        if ("Chicken Burger".equals(type)) {
            list.add(new Ingredient("Chicken Patty", 4.2, 260, "Patty", true));
            list.add(new Ingredient("Lettuce", 0.5, 10, "Topping", false));
        } else if ("Fish Burger".equals(type)) {
            list.add(new Ingredient("Fish Patty", 4.4, 240, "Patty", true));
            list.add(new Ingredient("Tartar Sauce", 0.5, 80, "Sauce", false));
        } else {
            list.add(new Ingredient("Beef Patty", 4.5, 280, "Patty", true));
            list.add(new Ingredient("Cheese", 0.9, 110, "Topping", false));
        }
        return new Burger(type, list);
    }

    private Burger burger;
    private final ObservableList<Ingredient> currentList = FXCollections.observableArrayList();
    private final Label msgLabel = new Label("Ready");
    private final TextArea summaryArea = new TextArea();
    private final TextField qtyInput = new TextField("1");
    private final ComboBox<String> burgerBox = new ComboBox<>();

    @Override
    public void start(Stage stage) {
    	
        burgerBox.getItems().addAll("Beef Burger", "Chicken Burger", "Fish Burger");
        burgerBox.setValue("Beef Burger");

        ListView<Ingredient> currentView = new ListView<>(currentList);
        currentView.setPrefHeight(250);

        ObservableList<Ingredient> extraList = FXCollections.observableArrayList(
                new Ingredient("Cheese", 0.9, 110, "Topping", false),
                new Ingredient("Bacon", 1., 130, "Topping", false),
                new Ingredient("Lettuce", 0.5, 10, "Topping", false),
                new Ingredient("Tomato", 0.6, 15, "Topping", false),
                new Ingredient("Pickles", 0.4, 10, "Topping", false),
                new Ingredient("Tartar Sauce", 0.5, 80, "Sauce", false)
        );
        ListView<Ingredient> extraView = new ListView<>(extraList);
        extraView.setPrefHeight(180);

        Button addBtn = new Button("Add ->");
        Button removeBtn = new Button("<- Remove");
        Button calcBtn = new Button("Calculate Order");
        Button clearBtn = new Button("Clear Order");

        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(220);

        burgerBox.setOnAction(e -> {
            burger = createBurger(burgerBox.getValue());
            currentList.setAll(burger.getIngredients());
            refreshSummary("Switched to " + burger.getBurgerName());
        });

        addBtn.setOnAction(e -> {
            String res = burger.addIngredient(extraView.getSelectionModel().getSelectedItem());
            currentList.setAll(burger.getIngredients());
            refreshSummary(res);
        });

        removeBtn.setOnAction(e -> {
            String res = burger.removeIngredient(currentView.getSelectionModel().getSelectedItem());
            currentList.setAll(burger.getIngredients());
            refreshSummary(res);
        });

        calcBtn.setOnAction(e -> refreshSummary("Order summary updated"));
        
        qtyInput.textProperty().addListener((observable, oldValue, newValue) ->{
        	refreshSummary("Quantity updated");
        });

        clearBtn.setOnAction(e -> {
            burgerBox.setValue("Beef Burger");
            qtyInput.setText("1");
            burger = createBurger("Beef Burger");
            currentList.setAll(burger.getIngredients());
            refreshSummary("Order cleared");
        });

        VBox col1 = new VBox(8, new Label("Burger Type"), burgerBox, new Label("Quantity (1-5)"), qtyInput, calcBtn, clearBtn, new Label("Feedback"), msgLabel);
        VBox col2 = new VBox(8, new Label("Current Ingredients"), currentView, removeBtn, new Label("Available Extras"), extraView, addBtn);
        VBox col3 = new VBox(8, new Label("Order Summary"), summaryArea);

        col1.setPrefWidth(180);
        col2.setPrefWidth(320);
        col3.setPrefWidth(280);

        HBox root = new HBox(12, col1, col2, col3);
        root.setPadding(new Insets(12));

        burger = createBurger("Beef Burger");
        currentList.setAll(burger.getIngredients());
        refreshSummary("Loaded Beef Burger");

        stage.setScene(new Scene(root, 820, 480));
        stage.setTitle("Burger Order Station");
        stage.show();
    }

    private void refreshSummary(String msg) {
        int qty;
        try {
            qty = Integer.parseInt(qtyInput.getText().trim());
        } catch (NumberFormatException ex) {
            msgLabel.setText("Quantity must be an integer from 1 to 5");
            return;
        }
        if (qty < 1 || qty > 5) {
            msgLabel.setText("Quantity must be between 1 and 5");
            summaryArea.clear();
            return;
        }

        msgLabel.setText(msg);
        double unitPrice = burger.getUnitPrice();
        int unitCal = burger.getUnitCalories();

        StringBuilder sb = new StringBuilder();
        sb.append("Burger: ").append(burger.getBurgerName()).append("\n");
        sb.append("Quantity: ").append(qty).append("\n");
        sb.append("Ingredients:\n");
        for (Ingredient i : burger.getIngredients()) {
            sb.append(" - ").append(i.getName())
              .append(" ($").append(i.getPrice())
              .append(", ").append(i.getCalories()).append(" kcal)\n");
        }
        sb.append("Unit Price: $").append(String.format("%.2f", unitPrice)).append("\n");
        sb.append("Unit Calories: ").append(unitCal).append(" kcal\n");
        sb.append("Total Price: $").append(String.format("%.2f", unitPrice * qty)).append("\n");
        sb.append("Total Calories: ").append(unitCal * qty).append(" kcal\n");
        summaryArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        launch(args);
    }
}