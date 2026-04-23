import React from 'react';

function Dashboard({ accounts, transactions }) {
  const totalAccounts = accounts?.length || 0;
  const totalBalance = accounts?.reduce((sum, acc) => sum + (acc.balance || 0), 0) || 0;
  const totalTransactions = transactions?.length || 0;
  const recentTransactions = transactions?.slice(0, 5) || [];

  return (
    <div className="dashboard">
      <h2>Dashboard Overview</h2>
      <div className="dashboard-stats">
        <div className="stat-card">
          <h3>Total Accounts</h3>
          <div className="stat-number">{totalAccounts}</div>
        </div>
        <div className="stat-card">
          <h3>Total Balance</h3>
          <div className="stat-number">${totalBalance.toLocaleString()}</div>
        </div>
        <div className="stat-card">
          <h3>Total Transactions</h3>
          <div className="stat-number">{totalTransactions}</div>
        </div>
      </div>

      <div className="recent-transactions">
        <h3>Recent Transactions</h3>
        {recentTransactions.length > 0 ? (
          recentTransactions.map(transaction => (
            <div key={transaction.id} className="transaction-item">
              <div>
                <strong>{transaction.transactionId}</strong>
                <div>{transaction.accountName}</div>
                <small>{transaction.date ? new Date(transaction.date).toLocaleString() : 'No date'}</small>
              </div>
              <div>
                <div className={transaction.type === 'deposit' ? 'transaction-deposit' : 'transaction-withdraw'}>
                  {transaction.type === 'deposit' ? '+' : '-'} ${transaction.amount?.toLocaleString() || 0}
                </div>
                <small>{transaction.description || '-'}</small>
              </div>
            </div>
          ))
        ) : (
          <p>No transactions yet</p>
        )}
      </div>
    </div>
  );
}

export default Dashboard;