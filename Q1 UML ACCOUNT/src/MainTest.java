package com.bank.accounts;

import java.util.ArrayList;
import java.util.List;
interface Statement {
    String generateStatement();
}

abstract class Account implements Statement {
    private final String accountNumber;
    private double balance;
    protected Customer customer;
    
    public Account(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public double getBalance() {
        return balance;
    }
    
    protected void setBalance(double balance) {
        this.balance = balance;
    }
    
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
    
    public abstract void withdraw(double amount);
    
    @Override
    public String generateStatement() {
        return "Account: " + accountNumber + ", Balance: UGX " + balance;
    }
}

class SavingsAccount extends Account {
    private final double interestRate;
    
    public SavingsAccount(String accountNumber, double balance, double interestRate) {
        super(accountNumber, balance);
        this.interestRate = interestRate;
    }
    
    @Override
    public void withdraw(double amount) {
        if (amount > 0 && getBalance() >= amount) {
            setBalance(getBalance() - amount);
        } else {
            System.out.println("Withdrawal failed: Insufficient funds");
        }
    }
    
    public void addInterest() {
        double interest = getBalance() * (interestRate / 100);
        setBalance(getBalance() + interest);
    }
    
    public double getInterestRate() {
        return interestRate;
    }
}
class CurrentAccount extends Account {
    private final double overdraftLimit;
    
    public CurrentAccount(String accountNumber, double balance, double overdraftLimit) {
        super(accountNumber, balance);
        this.overdraftLimit = overdraftLimit;
    }
    
    @Override
    public void withdraw(double amount) {
        if (amount > 0 && (getBalance() - amount) >= -overdraftLimit) {
            setBalance(getBalance() - amount);
        } else {
            System.out.println("Withdrawal failed: Exceeds overdraft limit");
        }
    }
    
    public double getOverdraftLimit() {
        return overdraftLimit;
    }
}

class Customer {
    private final String name;
    private final String customerId;
    private final List<Account> accounts;
    
    public Customer(String name, String customerId) {
        this.name = name;
        this.customerId = customerId;
        this.accounts = new ArrayList<>();
    }
    
    public void addAccount(Account account) {
        accounts.add(account);
        account.customer = this;
    }
    
    public double totalWorth() {
        double total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }
    
    public String getName() {
        return name;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public List<Account> getAccounts() {
        return accounts;
    }
}

public class MainTest {
    public static void main(String[] args) {
      
        Customer customer = new Customer("John Doe", "CUST001");
        SavingsAccount savings = new SavingsAccount("SAV001", 1000000, 5.0);
        CurrentAccount current = new CurrentAccount("CUR001", 500000, 200000);
        customer.addAccount(savings);
        customer.addAccount(current);
        System.out.println("=== Testing Transactions ===");
        savings.deposit(500000);
        System.out.println("Savings after deposit: UGX " + savings.getBalance());
        
        savings.withdraw(200000);
        System.out.println("Savings after withdrawal: UGX " + savings.getBalance());
        
        savings.addInterest();
        System.out.println("Savings after interest: UGX " + savings.getBalance());
        
        current.deposit(300000);
        System.out.println("Current after deposit: UGX " + current.getBalance());
        
        current.withdraw(400000);
        System.out.println("Current after withdrawal: UGX " + current.getBalance());
        
        current.withdraw(500000);
        System.out.println("\n=== Account Statements ===");
        System.out.println(savings.generateStatement());
        System.out.println(current.generateStatement());
        System.out.println("\n=== Customer Summary ===");
        System.out.println("Customer: " + customer.getName());
        System.out.println("Total Worth: UGX " + customer.totalWorth());
        System.out.println("Number of Accounts: " + customer.getAccounts().size());
    }
}
