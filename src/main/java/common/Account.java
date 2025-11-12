package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Account extends Remote {
    Boolean deposit(double ammount) throws RemoteException;
    Boolean withdraw(double ammount) throws RemoteException;
    Boolean transfer(int destinationAccountNumber, double amount) throws RemoteException;
    int getNumber() throws RemoteException;
    double getBalance() throws RemoteException;
    void login() throws RemoteException;
    void logout() throws RemoteException;
    void lockAcc() throws RemoteException;
    void unlockAcc() throws RemoteException;
    void setRegistryToCallOtherServer(String ipAddress) throws RemoteException;
    void receiveSignalSuccessful() throws RemoteException;
    void CallAllOtherToLockAcc() throws RemoteException;
    void CallAllOtherToUnLockAcc() throws RemoteException;
    void CallAllOtherToDeposit(double ammount) throws RemoteException;
    void CallAllOtherToWithdraw(double ammount) throws RemoteException;
    void CallAllOtherToTransfer(int destinationAccountNumber, double amount) throws RemoteException;
}