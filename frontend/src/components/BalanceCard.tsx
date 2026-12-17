type BalanceCardProps = {
    balance: number
    currency: string
    status: string
}

function BalanceCard({ balance, currency, status }: BalanceCardProps) {
    return (
        <section className="mt-10 rounded-2xl bg-gradient-to-r from-violet-700 to-indigo-700 p-8 shadow-xl">
            <p className="text-violet-100">Available Balance</p>

            <h2 className="mt-3 text-4xl font-bold">
                {currency}{balance.toLocaleString('en-IN', {
                minimumFractionDigits: 2,
            })}
            </h2>

            <p className="mt-3 text-sm text-violet-200">
                Wallet Status: {status}
            </p>
        </section>
    )
}

export default BalanceCard