
import { useState, type FormEvent } from 'react'

import {
    depositMoney,
    withdrawMoney,
    transferMoney,
} from '../services/transactionService'

type QuickActionsProps = {
    onDepositSuccess: (newBalance: number) => void
}

function QuickActions({ onDepositSuccess }: QuickActionsProps) {

    const [showDepositForm, setShowDepositForm] = useState(false)
    const [showWithdrawForm, setShowWithdrawForm] = useState(false)
    const [showTransferForm, setShowTransferForm] = useState(false)

    const [recipientEmail, setRecipientEmail] = useState('')
    const [amount, setAmount] = useState('')
    const [description, setDescription] = useState('')

    const [loading, setLoading] = useState(false)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    const resetForms = () => {
        setShowDepositForm(false)
        setShowWithdrawForm(false)
        setShowTransferForm(false)
        setRecipientEmail('')
        setAmount('')
        setDescription('')
        setError('')
        setMessage('')
    }

    const validateAmount = () => {
        const numericAmount = Number(amount)

        if (!Number.isFinite(numericAmount) || numericAmount <= 0) {
            setError('Enter a valid amount greater than zero.')
            return false
        }

        if (!/^\d+(\.\d{1,2})?$/.test(amount)) {
            setError('Amount can have at most 2 decimal places.')
            return false
        }

        return true
    }

    const handleDeposit = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault()

        if (!validateAmount()) return

        setLoading(true)
        setError('')
        setMessage('')

        try {
            const response = await depositMoney({
                amount: Number(amount),
                description: description.trim() || undefined,
            })

            onDepositSuccess(response.walletBalance)

            setMessage(
                `Deposit successful! Transaction ID: ${response.transactionId}`
            )

            setAmount('')
            setDescription('')
            setShowDepositForm(false)

        } catch {
            setError('Deposit failed. Please try again.')
        } finally {
            setLoading(false)
        }
    }

    const handleWithdraw = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault()

        if (!validateAmount()) return

        setLoading(true)
        setError('')
        setMessage('')

        try {
            const response = await withdrawMoney({
                amount: Number(amount),
                description: description.trim() || undefined,
            })

            onDepositSuccess(response.walletBalance)

            setMessage(
                `Withdrawal successful! Transaction ID: ${response.transactionId}`
            )

            setAmount('')
            setDescription('')
            setShowWithdrawForm(false)

        } catch {
            setError(
                'Withdrawal failed. Check your available balance and try again.'
            )
        } finally {
            setLoading(false)
        }
    }

    const handleTransfer = async (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault()

        if (!recipientEmail.trim()) {
            setError('Recipient email is required.')
            return
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(recipientEmail.trim())) {
            setError('Enter a valid recipient email.')
            return
        }

        if (!validateAmount()) return

        setLoading(true)
        setError('')
        setMessage('')

        try {
            const response = await transferMoney({
                recipientEmail: recipientEmail.trim(),
                amount: Number(amount),
                description: description.trim() || undefined,
            })

            onDepositSuccess(response.remainingBalance)

            setMessage(
                `Transfer successful! Reference: ${response.transferReference}`
            )

            setRecipientEmail('')
            setAmount('')
            setDescription('')
            setShowTransferForm(false)

        } catch {
            setError(
                'Transfer failed. Check the recipient email and available balance.'
            )
        } finally {
            setLoading(false)
        }
    }

    const toggleDeposit = () => {
        const shouldOpen = !showDepositForm
        resetForms()
        setShowDepositForm(shouldOpen)
    }

    const toggleWithdraw = () => {
        const shouldOpen = !showWithdrawForm
        resetForms()
        setShowWithdrawForm(shouldOpen)
    }

    const toggleTransfer = () => {
        const shouldOpen = !showTransferForm
        resetForms()
        setShowTransferForm(shouldOpen)
    }

    const inputClass =
        'mb-4 w-full min-w-0 rounded-lg border border-slate-700 bg-slate-950 p-3 text-white outline-none focus:border-violet-500'

    return (
        <section className="mt-6 md:mt-8" id="quick-actions">

            <h3 className="mb-3 text-lg font-semibold md:mb-4 md:text-xl">
                Quick Actions
            </h3>

            <div className="grid grid-cols-3 gap-2 sm:gap-4">

                <button
                    type="button"
                    onClick={toggleDeposit}
                    className="rounded-xl border border-slate-800 bg-slate-900 p-3 text-center transition hover:border-violet-500 sm:p-5 sm:text-left"
                >
                    <span className="text-xl text-emerald-400 sm:text-2xl">＋</span>
                    <p className="mt-2 text-sm font-semibold sm:text-base">Deposit</p>
                    <p className="hidden text-sm text-slate-400 sm:block">Add money</p>
                </button>

                <button
                    type="button"
                    onClick={toggleWithdraw}
                    className="rounded-xl border border-slate-800 bg-slate-900 p-3 text-center transition hover:border-violet-500 sm:p-5 sm:text-left"
                >
                    <span className="text-xl text-rose-400 sm:text-2xl">－</span>
                    <p className="mt-2 text-sm font-semibold sm:text-base">Withdraw</p>
                    <p className="hidden text-sm text-slate-400 sm:block">Withdraw money</p>
                </button>

                <button
                    type="button"
                    onClick={toggleTransfer}
                    className="rounded-xl border border-slate-800 bg-slate-900 p-3 text-center transition hover:border-violet-500 sm:p-5 sm:text-left"
                >
                    <span className="text-xl text-violet-400 sm:text-2xl">⇄</span>
                    <p className="mt-2 text-sm font-semibold sm:text-base">Transfer</p>
                    <p className="hidden text-sm text-slate-400 sm:block">Send money</p>
                </button>

            </div>

            {showDepositForm && (
                <form
                    onSubmit={handleDeposit}
                    className="mt-5 w-full max-w-lg rounded-xl border border-slate-800 bg-slate-900 p-4 sm:p-6"
                >
                    <h4 className="mb-5 text-lg font-semibold">
                        Deposit Money
                    </h4>

                    <label className="mb-2 block text-sm text-slate-300">
                        Amount (INR)
                    </label>

                    <input
                        type="number"
                        min="0.01"
                        step="0.01"
                        value={amount}
                        onChange={(e) => setAmount(e.target.value)}
                        placeholder="Enter amount"
                        required
                        className={inputClass}
                    />

                    <label className="mb-2 block text-sm text-slate-300">
                        Description (optional)
                    </label>

                    <input
                        type="text"
                        maxLength={255}
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                        placeholder="e.g. Initial deposit"
                        className={inputClass}
                    />

                    {error && (
                        <p className="mb-4 text-sm text-red-400">{error}</p>
                    )}

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full rounded-lg bg-violet-600 p-3 font-semibold hover:bg-violet-700 disabled:opacity-50"
                    >
                        {loading ? 'Processing...' : 'Confirm Deposit'}
                    </button>
                </form>
            )}

            {showWithdrawForm && (
                <form
                    onSubmit={handleWithdraw}
                    className="mt-5 w-full max-w-lg rounded-xl border border-slate-800 bg-slate-900 p-4 sm:p-6"
                >
                    <h4 className="mb-5 text-lg font-semibold">
                        Withdraw Money
                    </h4>

                    <label className="mb-2 block text-sm text-slate-300">
                        Amount (INR)
                    </label>

                    <input
                        type="number"
                        min="0.01"
                        step="0.01"
                        value={amount}
                        onChange={(e) => setAmount(e.target.value)}
                        placeholder="Enter amount"
                        required
                        className={inputClass}
                    />

                    <label className="mb-2 block text-sm text-slate-300">
                        Description (optional)
                    </label>

                    <input
                        type="text"
                        maxLength={255}
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                        placeholder="e.g. ATM withdrawal"
                        className={inputClass}
                    />

                    {error && (
                        <p className="mb-4 text-sm text-red-400">{error}</p>
                    )}

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full rounded-lg bg-violet-600 p-3 font-semibold hover:bg-violet-700 disabled:opacity-50"
                    >
                        {loading ? 'Processing...' : 'Confirm Withdrawal'}
                    </button>
                </form>
            )}

            {showTransferForm && (
                <form
                    onSubmit={handleTransfer}
                    className="mt-5 w-full max-w-lg rounded-xl border border-slate-800 bg-slate-900 p-4 sm:p-6"
                >
                    <h4 className="mb-5 text-lg font-semibold">
                        Transfer Money
                    </h4>

                    <label className="mb-2 block text-sm text-slate-300">
                        Recipient Email
                    </label>

                    <input
                        type="email"
                        maxLength={255}
                        value={recipientEmail}
                        onChange={(e) => setRecipientEmail(e.target.value)}
                        placeholder="receiver@example.com"
                        required
                        className={inputClass}
                    />

                    <label className="mb-2 block text-sm text-slate-300">
                        Amount (INR)
                    </label>

                    <input
                        type="number"
                        min="0.01"
                        step="0.01"
                        value={amount}
                        onChange={(e) => setAmount(e.target.value)}
                        placeholder="Enter amount"
                        required
                        className={inputClass}
                    />

                    <label className="mb-2 block text-sm text-slate-300">
                        Description (optional)
                    </label>

                    <input
                        type="text"
                        maxLength={255}
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                        placeholder="e.g. Payment for lunch"
                        className={inputClass}
                    />

                    {error && (
                        <p className="mb-4 text-sm text-red-400">{error}</p>
                    )}

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full rounded-lg bg-violet-600 p-3 font-semibold hover:bg-violet-700 disabled:opacity-50"
                    >
                        {loading ? 'Processing...' : 'Confirm Transfer'}
                    </button>
                </form>
            )}

            {message && (
                <p className="mt-4 break-all text-sm text-green-400">
                    {message}
                </p>
            )}

        </section>
    )
}

export default QuickActions
