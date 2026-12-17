
import type { TransactionHistoryItem } from '../services/transactionService'

type TransactionTableProps = {
    transactions: TransactionHistoryItem[]
    page: number
    totalPages: number
    totalElements: number
    onPageChange: (page: number) => void
}

function TransactionTable({
                              transactions,
                              page,
                              totalPages,
                              totalElements,
                              onPageChange,
                          }: TransactionTableProps) {

    const formatDate = (date: string) => {
        return new Date(date).toLocaleString('en-IN', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
        })
    }

    const isCredit = (type: string) => type === 'DEPOSIT'

    const formatAmount = (transaction: TransactionHistoryItem) => {
        const prefix = isCredit(transaction.type) ? '+' : '-'

        return `${prefix}₹${transaction.amount.toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`
    }

    const getStatusStyle = (status: string) => {
        switch (status) {
            case 'SUCCESS':
                return 'border border-emerald-500/20 bg-emerald-500/10 text-emerald-400'
            case 'PENDING':
                return 'border border-amber-500/20 bg-amber-500/10 text-amber-400'
            case 'FAILED':
                return 'border border-rose-500/20 bg-rose-500/10 text-rose-400'
            default:
                return 'border border-slate-500/20 bg-slate-500/10 text-slate-400'
        }
    }

    const getTypeStyle = (type: string) => {
        switch (type) {
            case 'DEPOSIT':
                return 'bg-emerald-500/10 text-emerald-400'
            case 'WITHDRAWAL':
                return 'bg-rose-500/10 text-rose-400'
            case 'TRANSFER':
                return 'bg-violet-500/10 text-violet-400'
            default:
                return 'bg-slate-500/10 text-slate-400'
        }
    }

    const pagination = (
        <div className="mt-5 flex items-center justify-between gap-3">
            <button
                onClick={() => onPageChange(page - 1)}
                disabled={page <= 0}
                className="rounded-lg border border-slate-700 px-3 py-2 text-sm text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
            >
                Previous
            </button>

            <p className="whitespace-nowrap text-xs text-slate-400 sm:text-sm">
                Page {totalPages === 0 ? 0 : page + 1} of {totalPages}
            </p>

            <button
                onClick={() => onPageChange(page + 1)}
                disabled={page >= totalPages - 1}
                className="rounded-lg border border-slate-700 px-3 py-2 text-sm text-white transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
            >
                Next
            </button>
        </div>
    )

    return (
        <section className="mt-6 md:mt-10">

            <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
                <h3 className="text-lg font-semibold md:text-xl">
                    Transaction History
                </h3>

                <p className="text-xs text-slate-400 sm:text-sm">
                    {totalElements} transactions
                </p>
            </div>

            {/* Empty State */}
            {transactions.length === 0 ? (
                <div className="flex flex-col items-center justify-center rounded-xl border border-slate-800 bg-slate-900 px-5 py-12 text-center">
                    <div className="mb-3 rounded-full bg-slate-800 p-4">
                        <span className="text-2xl">₹</span>
                    </div>

                    <h4 className="font-semibold text-white">
                        No transactions yet
                    </h4>

                    <p className="mt-2 text-sm text-slate-400">
                        Your deposits, withdrawals and transfers will appear here.
                    </p>
                </div>
            ) : (
                <>
                    {/* Mobile Transaction Cards */}
                    <div className="space-y-3 md:hidden">
                        {transactions.map((transaction) => (
                            <article
                                key={transaction.transactionId}
                                className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                            >
                                <div className="flex items-start justify-between gap-3">
                                    <div className="min-w-0">
                                        <p className="break-words font-medium text-white">
                                            {transaction.description || transaction.type}
                                        </p>

                                        <p className="mt-1 text-xs text-slate-500">
                                            {formatDate(transaction.createdAt)}
                                        </p>
                                    </div>

                                    <p className={`shrink-0 text-right font-semibold ${
                                        isCredit(transaction.type)
                                            ? 'text-emerald-400'
                                            : 'text-rose-400'
                                    }`}>
                                        {formatAmount(transaction)}
                                    </p>
                                </div>

                                <div className="mt-4 flex items-center justify-between gap-2 border-t border-slate-800 pt-3">
                                    <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${getTypeStyle(transaction.type)}`}>
                                        {transaction.type}
                                    </span>

                                    <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${getStatusStyle(transaction.status)}`}>
                                        {transaction.status}
                                    </span>
                                </div>
                            </article>
                        ))}
                    </div>

                    {/* Desktop Transaction Table */}
                    <div className="hidden overflow-x-auto rounded-xl border border-slate-800 bg-slate-900 md:block">
                        <table className="w-full text-left">
                            <thead className="border-b border-slate-800 text-sm text-slate-400">
                            <tr>
                                <th className="p-4">Description</th>
                                <th className="p-4">Date</th>
                                <th className="p-4">Type</th>
                                <th className="p-4">Status</th>
                                <th className="p-4 text-right">Amount</th>
                            </tr>
                            </thead>

                            <tbody>
                            {transactions.map((transaction) => (
                                <tr
                                    key={transaction.transactionId}
                                    className="border-b border-slate-800 last:border-0 hover:bg-slate-800/40"
                                >
                                    <td className="p-4 font-medium">
                                        {transaction.description || transaction.type}
                                    </td>

                                    <td className="p-4 text-sm text-slate-400">
                                        {formatDate(transaction.createdAt)}
                                    </td>

                                    <td className="p-4">
                                            <span className={`inline-flex rounded-full px-3 py-1 text-xs font-medium ${getTypeStyle(transaction.type)}`}>
                                                {transaction.type}
                                            </span>
                                    </td>

                                    <td className="p-4">
                                            <span className={`inline-flex rounded-full px-3 py-1 text-xs font-medium ${getStatusStyle(transaction.status)}`}>
                                                {transaction.status}
                                            </span>
                                    </td>

                                    <td className="p-4 text-right font-semibold">
                                            <span className={
                                                isCredit(transaction.type)
                                                    ? 'text-emerald-400'
                                                    : 'text-rose-400'
                                            }>
                                                {formatAmount(transaction)}
                                            </span>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                </>
            )}

            {pagination}
        </section>
    )
}

export default TransactionTable
