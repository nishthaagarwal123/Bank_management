import React, { useState, useEffect } from 'react';
import './App.css';
import Dashboard from './components/Dashboard';
import CreateAccount from './components/CreateAccount';
import Transaction from './components/Transaction';
import AccountList from './components/AccountList';
import TransactionHistory from './components/TransactionHistory';

const API_BASE_URL = 'http://localhost:8080/api';

function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);

  // Fetch accounts and transactions on component mount
  useEffect(() => {
    fetchAccounts();
    fetchTransactions();
  }, []);

  const fetchAccounts = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/accounts`);
      const data = await response.json();
      setAccounts(data);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching accounts:', error);
      alert('Failed to connect to backend. Please make sure the Java server is running on port 8080');
      setLoading(false);
    }
  };

  const fetchTransactions = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/transactions/all`);
      const data = await response.json();
      setTransactions(data);
    } catch (error) {
      console.error('Error fetching transactions:', error);
    }
  };

  const addAccount = async (account) => {
    try {
      const response = await fetch(`${API_BASE_URL}/accounts/create`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(account)
      });
      const data = await response.json();
      if (data.success) {
        alert('Account created successfully!');
        await fetchAccounts(); // Refresh the accounts list
        setActiveTab('accounts'); // Switch to accounts tab
        return true;
      } else {
        alert('Error creating account: ' + (data.message || 'Unknown error'));
        return false;
      }
    } catch (error) {
      console.error('Error:', error);
      alert('Failed to create account. Please check if backend server is running.');
      return false;
    }
  };

  const processTransaction = async (transaction) => {
    try {
      const response = await fetch(`${API_BASE_URL}/transactions`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...transaction,
          accountId: parseInt(transaction.accountId)
        })
      });
      const data = await response.json();
      if (data.success) {
        alert('Transaction completed successfully!');
        await Promise.all([fetchAccounts(), fetchTransactions()]); // Refresh both
        setActiveTab('dashboard'); // Go to dashboard
        return true;
      } else {
        alert(data.message || 'Transaction failed');
        return false;
      }
    } catch (error) {
      console.error('Error:', error);
      alert('Transaction failed. Please check if backend server is running.');
      return false;
    }
  };

  if (loading) {
    return (
      <div className="App">
        <header className="app-header">
          <h1>🏦 Bank Management System</h1>
          <p>Connecting to backend server...</p>
        </header>
        <div style={{ textAlign: 'center', marginTop: '50px' }}>
          <div className="loading-spinner">Loading...</div>
          <p>Make sure Java backend is running on http://localhost:8080</p>
        </div>
      </div>
    );
  }

  return (
    <div className="App">
      <header className="app-header">
        <h1>🏦 Bank Management System</h1>
        <p>Manage accounts, transactions, and more</p>
      </header>

      <nav className="nav-tabs">
        <button 
          className={activeTab === 'dashboard' ? 'active' : ''}
          onClick={() => setActiveTab('dashboard')}
        >
          📊 Dashboard
        </button>
        <button 
          className={activeTab === 'accounts' ? 'active' : ''}
          onClick={() => setActiveTab('accounts')}
        >
          👥 Accounts
        </button>
        <button 
          className={activeTab === 'create' ? 'active' : ''}
          onClick={() => setActiveTab('create')}
        >
          ➕ Create Account
        </button>
        <button 
          className={activeTab === 'transaction' ? 'active' : ''}
          onClick={() => setActiveTab('transaction')}
        >
          💸 Transaction
        </button>
        <button 
          className={activeTab === 'history' ? 'active' : ''}
          onClick={() => setActiveTab('history')}
        >
          📜 History
        </button>
      </nav>

      <main className="main-content">
        {activeTab === 'dashboard' && (
          <Dashboard accounts={accounts} transactions={transactions} />
        )}
        {activeTab === 'accounts' && (
          <AccountList accounts={accounts} />
        )}
        {activeTab === 'create' && (
          <CreateAccount addAccount={addAccount} />
        )}
        {activeTab === 'transaction' && (
          <Transaction accounts={accounts} processTransaction={processTransaction} />
        )}
        {activeTab === 'history' && (
          <TransactionHistory transactions={transactions} accounts={accounts} />
        )}
      </main>
    </div>
  );
}

export default App;