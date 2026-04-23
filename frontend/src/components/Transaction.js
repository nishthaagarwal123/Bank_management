import React, { useState } from 'react';

function Transaction({ accounts, processTransaction }) {
  const [formData, setFormData] = useState({
    type: 'deposit',
    amount: '',
    accountId: '',
    description: ''
  });
  const [processing, setProcessing] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.amount || !formData.accountId) {
      alert('Please select account and enter amount');
      return;
    }

    const amount = parseFloat(formData.amount);
    if (isNaN(amount) || amount <= 0) {
      alert('Please enter a valid amount');
      return;
    }

    setProcessing(true);
    const success = await processTransaction({
      ...formData,
      amount: amount
    });
    setProcessing(false);

    if (success) {
      setFormData({
        type: 'deposit',
        amount: '',
        accountId: '',
        description: ''
      });
    }
  };

  return (
    <div className="transaction">
      <h2>Process Transaction</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Transaction Type</label>
          <select name="type" value={formData.type} onChange={handleChange} disabled={processing}>
            <option value="deposit">Deposit</option>
            <option value="withdraw">Withdraw</option>
          </select>
        </div>
        <div className="form-group">
          <label>Select Account</label>
          <select name="accountId" value={formData.accountId} onChange={handleChange} required disabled={processing}>
            <option value="">Select an account</option>
            {accounts.map(account => (
              <option key={account.id} value={account.id}>
                {account.name} - {account.accountNumber} (Balance: ${account.balance?.toLocaleString() || 0})
              </option>
            ))}
          </select>
        </div>
        <div className="form-group">
          <label>Amount ($)</label>
          <input
            type="number"
            name="amount"
            value={formData.amount}
            onChange={handleChange}
            placeholder="Enter amount"
            min="0.01"
            step="0.01"
            required
            disabled={processing}
          />
        </div>
        <div className="form-group">
          <label>Description (Optional)</label>
          <input
            type="text"
            name="description"
            value={formData.description}
            onChange={handleChange}
            placeholder="Enter description"
            disabled={processing}
          />
        </div>
        <button type="submit" className="submit-btn" disabled={processing}>
          {processing ? 'Processing...' : 'Process Transaction'}
        </button>
      </form>
    </div>
  );
}

export default Transaction;