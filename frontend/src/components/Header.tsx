function Header() {
    return (
        <header className="flex flex-wrap items-center justify-between gap-4">
            <div>
                <h2 className="text-3xl font-bold">Dashboard</h2>
                <p className="mt-1 text-slate-400">
                    Welcome back! Here's your wallet overview.
                </p>
            </div>

            <div className="rounded-lg border border-slate-700 px-4 py-2">
                <span className="text-sm text-slate-300">My Account</span>
            </div>
        </header>
    )
}

export default Header