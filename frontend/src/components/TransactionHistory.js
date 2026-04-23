import React, { useState } from 'react';

function TransactionHistory({ transactions, accounts }) {
  const [filter, setFilter] = useState('all');

  const getFilteredTransactions = () => {
    if (!transactions) return [];
    if (filter === 'all') return transactions;
    return transactions.filter(t => t.type === filter);
  };

  const filteredTransactions = getFilteredTransactions();

  return (
    <div className="transaction-history">
      <h2>Transaction History</h2>
      <div className="history-filters">
        <label>Filter by type:</label>
        <select value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="all">All Transactions</option>
          <option value="deposit">Deposits Only</option>
          <option value="withdraw">Withdrawals Only</option>
        </select>
      </div>

      {filteredTransactions.length > 0 ? (
        <div className="history-table">
          <table>
            <thead>
              <tr>
                <th>Transaction ID</th>
                <th>Date</th>
                <th>Account</th>
                <th>Type</th>
                <th>Amount</th>
                <th>Description</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {filteredTransactions.map(transaction => (
                <tr key={transaction.id}>
                  <td>{transaction.transactionId}</td>
                  <td>{transaction.date ? new Date(transaction.date).toLocaleString() : 'N/A'}</td>
                  <td>{transaction.accountName}</td>
                  <td>{transaction.type === 'deposit' ? '💰 Deposit' : '💸 Withdraw'}</td>
                  <td className={transaction.type === 'deposit' ? 'transaction-deposit' : 'transaction-withdraw'}>
                    {transaction.type === 'deposit' ? '+' : '-'} ${transaction.amount?.toLocaleString() || 0}
                  </td>
                  <td>{transaction.description || '-'}</td>
                  <td className="status-completed">✓ {transaction.status || 'completed'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <p>No transactions found</p>
      )}
    </div>
  );
}

export default TransactionHistory;