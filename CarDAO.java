
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CarDAO {

    // Добавяне на автомобил
    public boolean addCar(Car car) {
        String sql = "INSERT INTO Cars (Brand, Model, Year, Price) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (connection == null) return false;

            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, car.getBrand());
            statement.setString(2, car.getModel());
            statement.setInt(3, car.getYear());
            statement.setDouble(4, car.getPrice());

            statement.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Грешка при добавяне!");
            e.printStackTrace();
            return false;
        }
    }

    // Показване на всички автомобили
    public ArrayList<Car> getAllCars() {
        ArrayList<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM Cars";

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (connection == null) return cars;

            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                Car car = new Car(
                    result.getInt("Id"),
                    result.getString("Brand"),
                    result.getString("Model"),
                    result.getInt("Year"),
                    result.getDouble("Price")
                );

                cars.add(car);
            }

        } catch (SQLException e) {
            System.out.println("Грешка при зареждане!");
            e.printStackTrace();
        }

        return cars;
    }

    // Изтриване на автомобил
    public boolean deleteCar(int id) {
        String sql = "DELETE FROM Cars WHERE Id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (connection == null) return false;

            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Грешка при изтриване!");
            e.printStackTrace();
            return false;
        }
    }

    // Редактиране на автомобил
    public boolean updateCar(Car car) {
        String sql = "UPDATE Cars SET Brand = ?, Model = ?, Year = ?, Price = ? WHERE Id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (connection == null) return false;

            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, car.getBrand());
            statement.setString(2, car.getModel());
            statement.setInt(3, car.getYear());
            statement.setDouble(4, car.getPrice());
            statement.setInt(5, car.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Грешка при редактиране!");
            e.printStackTrace();
            return false;
        }
    }
}
