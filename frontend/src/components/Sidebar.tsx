
export type MobileScreen = 'home' | 'wallet' | 'activity'

type SidebarProps = {
    onLogout: () => void
    activeScreen: MobileScreen
    onNavigate: (screen: MobileScreen) => void
}

function Sidebar({
                     onLogout,
                     activeScreen,
                     onNavigate,
                 }: SidebarProps) {

    const navItems: {
        id: MobileScreen
        label: string
        icon: string
    }[] = [
        { id: 'home', label: 'Home', icon: '⌂' },
        { id: 'wallet', label: 'Wallet', icon: '₹' },
        { id: 'activity', label: 'Activity', icon: '↕' },
    ]

    return (
        <>
            {/* Desktop Sidebar */}
            <aside className="hidden md:sticky md:top-0 md:flex md:h-screen md:w-64 shrink-0 flex-col border-r border-slate-800 bg-slate-950 p-6">

                <h1 className="text-2xl font-bold text-violet-400">
                    Wallet<span className="text-white">Ledger</span>
                </h1>

                <nav className="mt-12 space-y-3">
                    <a
                        href="#dashboard"
                        className="block rounded-lg bg-violet-600 px-4 py-3 font-medium"
                    >
                        Dashboard
                    </a>

                    <a
                        href="#wallet"
                        className="block rounded-lg px-4 py-3 text-slate-400 hover:bg-slate-800 hover:text-white"
                    >
                        My Wallet
                    </a>

                    <a
                        href="#transactions"
                        className="block rounded-lg px-4 py-3 text-slate-400 hover:bg-slate-800 hover:text-white"
                    >
                        Transactions
                    </a>
                </nav>

                <div className="mt-auto">
                    <button
                        onClick={onLogout}
                        className="w-full rounded-lg border border-red-500/30 px-4 py-3 text-left font-medium text-red-400 transition hover:bg-red-500/10"
                    >
                        Logout
                    </button>

                    <p className="mt-5 text-sm text-slate-500">
                        Wallet Ledger System
                    </p>
                </div>
            </aside>

            {/* Mobile Bottom Navigation */}
            <nav className="fixed bottom-0 left-0 z-50 grid w-full grid-cols-4 border-t border-slate-800 bg-slate-950/95 px-2 pt-2 pb-[max(10px,env(safe-area-inset-bottom))] backdrop-blur md:hidden">

                {navItems.map((item) => {
                    const isActive = activeScreen === item.id

                    return (
                        <button
                            key={item.id}
                            type="button"
                            onClick={() => onNavigate(item.id)}
                            className={`flex flex-col items-center justify-center gap-1 rounded-xl py-2 transition ${
                                isActive
                                    ? 'text-violet-400'
                                    : 'text-slate-500 hover:text-white'
                            }`}
                        >
                            <span className="text-xl">{item.icon}</span>
                            <span className="text-xs font-medium">
                                {item.label}
                            </span>
                            {isActive && (
                                <span className="mt-0.5 h-1 w-5 rounded-full bg-violet-500" />
                            )}
                        </button>
                    )
                })}

                <button
                    type="button"
                    onClick={onLogout}
                    className="flex flex-col items-center justify-center gap-1 rounded-xl py-2 text-red-400 transition hover:text-red-300"
                >
                    <span className="text-xl">⇥</span>
                    <span className="text-xs font-medium">Logout</span>
                </button>
            </nav>
        </>
    )
}

export default Sidebar
