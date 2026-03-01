import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;





// Төлем стратегиясының интерфейсі
interface IPaymentStrategy {
    void pay(double amount);
}

// Нақты стратегиялар
class CreditCardPayment implements IPaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("[Карта]: " + amount + " теңге банк картасымен төленді.");
    }
}

class PayPalPayment implements IPaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("[PayPal]: " + amount + " теңге PayPal арқылы аударылды.");
    }
}

class CryptoPayment implements IPaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("[Крипто]: " + amount + " теңге биткоин әмиянынан алынды.");
    }
}

// Контекст класы
class PaymentContext {
    private IPaymentStrategy strategy;

    public void setStrategy(IPaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void executePayment(double amount) {
        if (strategy == null) {
            System.out.println("Қате: Төлем әдісі таңдалмаған!");
        } else {
            strategy.pay(amount);
        }
    }
}

// ==========================================
// 2-ТАПСЫРМА: БАҚЫЛАУШЫ ПАТТЕРНІ (OBSERVER)
// ==========================================

// Бақылаушы интерфейсі
interface IObserver {
    void update(double rate);
}

// Субъект интерфейсі
interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers();
}

// Нақты субъект - Валюта биржасы
class CurrencyExchange implements ISubject {
    private List<IObserver> observers = new ArrayList<>();
    private double usdRate;

    public void setRate(double newRate) {
        System.out.println("\n--- БИРЖА: Доллар бағамы өзгерді: " + newRate + " ₸ ---");
        this.usdRate = newRate;
        notifyObservers();
    }

    @Override
    public void registerObserver(IObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IObserver observer : observers) {
            observer.update(usdRate);
        }
    }
}

// Нақты бақылаушылар
class Bank implements IObserver {
    @Override
    public void update(double rate) {
        System.out.println("[Банк]: Валюта айырбастау бағамы " + rate + " ₸ болып жаңартылды.");
    }
}

class NewsAgency implements IObserver {
    @Override
    public void update(double rate) {
        System.out.println("[Жаңалықтар]: Шұғыл хабар! Доллар бағамы " + rate + " теңгеге жетті.");
    }
}

class Broker implements IObserver {
    @Override
    public void update(double rate) {
        if (rate > 460) {
            System.out.println("[Брокер]: Бағам жоғары (" + rate + "). Акцияларды сатуды ұсынамын!");
        } else {
            System.out.println("[Брокер]: Бағам тұрақты (" + rate + "). Күте тұрамыз.");
        }
    }
}

// ==========================================
// НЕГІЗГІ КЛАСС (MAIN)
// ==========================================
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // --- СТРАТЕГИЯ ПАТТЕРНІН ТЕКСЕРУ ---
        System.out.println("=== 1-тапсырма: Төлем Стратегиясы ===");
        PaymentContext cart = new PaymentContext();

        System.out.println("Төлем түрін таңдаңыз: 1-Карта, 2-PayPal, 3-Крипто");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1" -> cart.setStrategy(new CreditCardPayment());
            case "2" -> cart.setStrategy(new PayPalPayment());
            case "3" -> cart.setStrategy(new CryptoPayment());
            default -> System.out.println("Қате таңдау, төлем жасалмады.");
        }

        cart.executePayment(15000.0);
        System.out.println("--------------------------------------\n");

        // --- БАҚЫЛАУШЫ ПАТТЕРНІН ТЕКСЕРУ ---
        System.out.println("=== 2-тапсырма: Бақылаушы (Observer) ===");
        CurrencyExchange exchange = new CurrencyExchange();

        // Бақылаушыларды құру
        IObserver kaspi = new Bank();
        IObserver habar = new NewsAgency();
        IObserver armanBroker = new Broker();

        // Тіркеу (Подписка)
        exchange.registerObserver(kaspi);
        exchange.registerObserver(habar);
        exchange.registerObserver(armanBroker);

        // Курсты өзгерту
        exchange.setRate(445.0);

        System.out.println("\n(Брокер жазылымнан бас тартты...)");
        exchange.removeObserver(armanBroker);

        // Курсты қайта өзгерту
        exchange.setRate(465.5);

        System.out.println("\nБағдарлама аяқталды.");
        scanner.close();
    }
}