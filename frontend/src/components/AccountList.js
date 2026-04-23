import React from 'react';

function AccountList({ accounts }) {
  return (
    <div className="account-list">
      <h2>All Accounts</h2>
      <div className="accounts-grid">
        {accounts && accounts.length > 0 ? (
          accounts.map(account => (
            <div key={account.id} className="account-card">
              <div className="account-header">
                <div className="account-name">{account.name}</div>
                <div className="account-number">{account.accountNumber}</div>
              </div>
              <div className="account-details">
                <p><strong>Email:</strong> {account.email}</p>
                <p><strong>Phone:</strong> {account.phone}</p>
                <p><strong>Created:</strong> {account.createdAt ? new Date(account.createdAt).toLocaleDateString() : 'N/A'}</p>
              </div>
              <div className="balance">
                Balance: ${(account.balance || 0).toLocaleString()}
              </div>
            </div>
          ))
        ) : (
          <p>No accounts created yet</p>
        )}
      </div>
    </div>
  );
}

export default AccountList;