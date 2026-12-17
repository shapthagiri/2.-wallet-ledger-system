
import { useEffect, useState, useCallback } from 'react'
import axios from 'axios'

import Sidebar, { type MobileScreen } from './components/Sidebar'
import Header from './components/Header'
import BalanceCard from './components/BalanceCard'
import QuickActions from './components/QuickActions'
import TransactionTable from './components/TransactionTable'
import Login from './components/Login'

import { getMyWallet } from './services/walletService'
import {
    getMyTransactions,
    type TransactionHistoryItem,
} from './services/transactionService'

import type { WalletResponse } from './types/wallet'

function App() {

    // Authentication
    const [isAuthenticated, setIsAuthenticated] = useState(
        () => Boolean(localStorage.getItem('accessToken'))
    )

    // Mobile navigation
    const [activeScreen, setActiveScreen] =
        useState<MobileScreen>('home')

    // Wallet
    const [wallet, setWallet] = useState<WalletResponse | null>(null)

    // Transactions
    const [transactions, setTransactions] = useState<
        TransactionHistoryItem[]
    >([])

    // Pagination
    const [currentPage, setCurrentPage] = useState(0)
    const [totalPages, setTotalPages] = useState(0)
    const [totalElements, setTotalElements] = useState(0)

    // Loading
    const [loading, setLoading] = useState(false)
    const [transactionsLoading, setTransactionsLoading] = useState(false)

    // Errors
    const [error, setError] = useState('')
    const [transactionError, setTransactionError] = useState('')

    // Logout
    const handleLogout = useCallback(() => {
        localStorage.removeItem('accessToken')

        setWallet(null)
        setTransactions([])
        setCurrentPage(0)
        setTotalPages(0)
        setTotalElements(0)
        setActiveScreen('home')

        setError('')
        setTransactionError('')

        setIsAuthenticated(false)
    }, [])

    // Fetch wallet
    useEffect(() => {
        if (!isAuthenticated) return

        let cancelled = false

        const fetchWallet = async () => {
            setLoading(true)
            setError('')

            try {
                const walletData = await getMyWallet()

                if (!cancelled) {
                    setWallet(walletData)
                }
            } catch (error) {
                if (!cancelled) {
                    setError('Unable to load wallet information.')

                    if (
                        axios.isAxiosError(error) &&
                        error.response?.status === 401
                    ) {
                        handleLogout()
                    }
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        fetchWallet()

        return () => {
            cancelled = true
        }
    }, [isAuthenticated, handleLogout])

    // Fetch paginated transactions
    const fetchTransactions = useCallback(async (page = 0) => {
        setTransactionsLoading(true)
        setTransactionError('')

        try {
            const response = await getMyTransactions(page, 10)

            setTransactions(response.content)
            setCurrentPage(response.page)
            setTotalPages(response.totalPages)
            setTotalElements(response.totalElements)
        } catch (error) {
            setTransactionError('Unable to load transaction history.')

            if (
                axios.isAxiosError(error) &&
                error.response?.status === 401
            ) {
                handleLogout()
            }
        } finally {
            setTransactionsLoading(false)
        }
    }, [handleLogout])

    // Load first transaction page after login
    useEffect(() => {
        if (!isAuthenticated) return

        fetchTransactions(0)
    }, [isAuthenticated, fetchTransactions])

    // Update balance after successful transaction
    const handleBalanceUpdate = (newBalance: number) => {
        setWallet((currentWallet) =>
            currentWallet
                ? {
                    ...currentWallet,
                    balance: newBalance,
                }
                : currentWallet
        )

        fetchTransactions(0)
    }

    // Login screen
    if (!isAuthenticated) {
        return (
            <Login
                onLoginSuccess={() => setIsAuthenticated(true)}
            />
        )
    }

    const formatDate = (date: string) => {
        return new Date(date).toLocaleString('en-IN', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
        })
    }

    const formatAmount = (transaction: TransactionHistoryItem) => {
        const prefix = transaction.type === 'DEPOSIT' ? '+' : '-'

        return `${prefix}₹${transaction.amount.toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`
    }

    // Dashboard
    return (
        <div className="min-h-screen bg-slate-950 text-white md:flex">

            <Sidebar
                onLogout={handleLogout}
                activeScreen={activeScreen}
                onNavigate={setActiveScreen}
            />

            <main className="min-w-0 w-full flex-1 px-4 pt-5 pb-28 sm:px-6 md:px-10 md:py-10 md:pb-10">

                {/* ================================== */}
                {/* DESKTOP DASHBOARD */}
                {/* ================================== */}

                <div className="hidden md:block">

                    <div id="dashboard">
                        <Header />
                    </div>

                    {loading && (
                        <p className="mt-6 text-sm text-violet-400">
                            Loading wallet information...
                        </p>
                    )}

                    {error && (
                        <p className="mt-6 text-sm text-red-400">
                            {error}
                        </p>
                    )}

                    <section id="wallet" className="mt-8">
                        {wallet && !loading && (
                            <>
                                <BalanceCard
                                    balance={wallet.balance}
                                    currency="₹"
                                    status={wallet.status}
                                />

                                <p className="mt-3 break-all text-xs text-slate-500">
                                    Wallet ID: {wallet.walletId}
                                </p>
                            </>
                        )}
                    </section>

                    <QuickActions
                        onDepositSuccess={handleBalanceUpdate}
                    />

                    <section id="transactions" className="mt-10">

                        {transactionsLoading && (
                            <p className="mb-3 text-sm text-violet-400">
                                Loading transactions...
                            </p>
                        )}

                        {transactionError && (
                            <p className="mb-3 text-sm text-red-400">
                                {transactionError}
                            </p>
                        )}

                        {!transactionsLoading && (
                            <TransactionTable
                                transactions={transactions}
                                page={currentPage}
                                totalPages={totalPages}
                                totalElements={totalElements}
                                onPageChange={fetchTransactions}
                            />
                        )}
                    </section>

                    <footer className="mt-10 border-t border-slate-800 pt-5 text-center text-xs text-slate-500">
                        Wallet Ledger System · Secure Digital Wallet
                    </footer>

                </div>

                {/* ================================== */}
                {/* MOBILE HOME SCREEN */}
                {/* ================================== */}

                {activeScreen === 'home' && (
                    <div className="md:hidden">

                        <Header />

                        <div className="mt-6">
                            <p className="text-sm text-slate-400">
                                Welcome back
                            </p>

                            <h2 className="mt-1 text-2xl font-bold">
                                Your Dashboard
                            </h2>
                        </div>

                        {loading && (
                            <p className="mt-5 text-sm text-violet-400">
                                Loading wallet information...
                            </p>
                        )}

                        {error && (
                            <p className="mt-5 text-sm text-red-400">
                                {error}
                            </p>
                        )}

                        {wallet && !loading && (
                            <div className="mt-5">
                                <BalanceCard
                                    balance={wallet.balance}
                                    currency="₹"
                                    status={wallet.status}
                                />
                            </div>
                        )}

                        <QuickActions
                            onDepositSuccess={handleBalanceUpdate}
                        />

                        {/* Recent Activity Preview */}
                        <section className="mt-8">

                            <div className="mb-4 flex items-center justify-between">
                                <h3 className="text-lg font-semibold">
                                    Recent Activity
                                </h3>

                                <button
                                    onClick={() => setActiveScreen('activity')}
                                    className="text-sm font-medium text-violet-400"
                                >
                                    View all
                                </button>
                            </div>

                            {transactionsLoading && (
                                <p className="text-sm text-violet-400">
                                    Loading transactions...
                                </p>
                            )}

                            {transactionError && (
                                <p className="text-sm text-red-400">
                                    {transactionError}
                                </p>
                            )}

                            {!transactionsLoading && transactions.length === 0 && (
                                <div className="rounded-xl border border-slate-800 bg-slate-900 p-6 text-center">
                                    <p className="font-medium">
                                        No recent activity
                                    </p>
                                    <p className="mt-2 text-sm text-slate-400">
                                        Your transactions will appear here.
                                    </p>
                                </div>
                            )}

                            {!transactionsLoading && (
                                <div className="space-y-3">
                                    {transactions.slice(0, 3).map((transaction) => (
                                        <div
                                            key={transaction.transactionId}
                                            className="flex items-center justify-between gap-3 rounded-xl border border-slate-800 bg-slate-900 p-4"
                                        >
                                            <div className="min-w-0">
                                                <p className="truncate font-medium">
                                                    {transaction.description || transaction.type}
                                                </p>

                                                <p className="mt-1 text-xs text-slate-500">
                                                    {formatDate(transaction.createdAt)}
                                                </p>
                                            </div>

                                            <p className={`shrink-0 text-sm font-semibold ${
                                                transaction.type === 'DEPOSIT'
                                                    ? 'text-emerald-400'
                                                    : 'text-rose-400'
                                            }`}>
                                                {formatAmount(transaction)}
                                            </p>
                                        </div>
                                    ))}
                                </div>
                            )}

                        </section>
                    </div>
                )}

                {/* ================================== */}
                {/* MOBILE WALLET SCREEN */}
                {/* ================================== */}

                {activeScreen === 'wallet' && (
                    <div className="md:hidden">

                        <Header />

                        <div className="mt-6">
                            <p className="text-sm text-slate-400">
                                Account overview
                            </p>

                            <h2 className="mt-1 text-2xl font-bold">
                                My Wallet
                            </h2>
                        </div>

                        {loading && (
                            <p className="mt-5 text-sm text-violet-400">
                                Loading wallet information...
                            </p>
                        )}

                        {error && (
                            <p className="mt-5 text-sm text-red-400">
                                {error}
                            </p>
                        )}

                        {wallet && !loading && (
                            <>
                                <div className="mt-6">
                                    <BalanceCard
                                        balance={wallet.balance}
                                        currency="₹"
                                        status={wallet.status}
                                    />
                                </div>

                                <section className="mt-6 overflow-hidden rounded-xl border border-slate-800 bg-slate-900">

                                    <div className="border-b border-slate-800 p-4">
                                        <p className="text-sm text-slate-400">
                                            Wallet details
                                        </p>
                                    </div>

                                    <div className="space-y-5 p-4">

                                        <div>
                                            <p className="text-xs text-slate-500">
                                                Wallet ID
                                            </p>

                                            <p className="mt-1 break-all text-sm font-medium">
                                                {wallet.walletId}
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-xs text-slate-500">
                                                Available balance
                                            </p>

                                            <p className="mt-1 text-lg font-semibold">
                                                ₹{wallet.balance.toLocaleString('en-IN', {
                                                minimumFractionDigits: 2,
                                                maximumFractionDigits: 2,
                                            })}
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-xs text-slate-500">
                                                Wallet status
                                            </p>

                                            <span className="mt-2 inline-flex rounded-full border border-emerald-500/20 bg-emerald-500/10 px-3 py-1 text-xs font-medium text-emerald-400">
                                                {wallet.status}
                                            </span>
                                        </div>

                                    </div>
                                </section>

                                <div className="mt-6">
                                    <h3 className="mb-3 text-lg font-semibold">
                                        Wallet Actions
                                    </h3>

                                    <QuickActions
                                        onDepositSuccess={handleBalanceUpdate}
                                    />
                                </div>
                            </>
                        )}
                    </div>
                )}

                {/* ================================== */}
                {/* MOBILE ACTIVITY SCREEN */}
                {/* ================================== */}

                {activeScreen === 'activity' && (
                    <div className="md:hidden">

                        <Header />

                        <div className="mt-6">
                            <p className="text-sm text-slate-400">
                                Your payment history
                            </p>

                            <h2 className="mt-1 text-2xl font-bold">
                                Activity
                            </h2>
                        </div>

                        {transactionError && (
                            <p className="mt-5 text-sm text-red-400">
                                {transactionError}
                            </p>
                        )}

                        {transactionsLoading ? (
                            <p className="mt-6 text-sm text-violet-400">
                                Loading transactions...
                            </p>
                        ) : (
                            <TransactionTable
                                transactions={transactions}
                                page={currentPage}
                                totalPages={totalPages}
                                totalElements={totalElements}
                                onPageChange={fetchTransactions}
                            />
                        )}

                    </div>
                )}

            </main>
        </div>
    )
}

export default App
