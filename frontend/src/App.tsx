import { useState, useEffect } from 'react';
import { authStore } from './services/auth';
import Login from './components/Auth/Login';
import Register from './components/Auth/Register';
import ChatWindow from './components/Chat/ChatWindow';
import Dashboard from './components/Dashboard/Dashboard';
import { MessageSquare, BarChart3, LogOut, User } from 'lucide-react';

type AuthView = 'login' | 'register';
type AppView = 'chat' | 'dashboard';

export default function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [authView, setAuthView] = useState<AuthView>('login');
  const [appView, setAppView] = useState<AppView>('chat');

  useEffect(() => {
    setIsAuthenticated(authStore.isAuthenticated());
  }, []);

  const handleAuth = () => {
    setIsAuthenticated(true);
  };

  const handleLogout = () => {
    authStore.logout();
    setIsAuthenticated(false);
    setAuthView('login');
  };

  if (!isAuthenticated) {
    if (authView === 'register') {
      return <Register onRegister={handleAuth} onSwitchToLogin={() => setAuthView('login')} />;
    }
    return <Login onLogin={handleAuth} onSwitchToRegister={() => setAuthView('register')} />;
  }

  const user = authStore.getUser();

  return (
    <div className="h-screen flex flex-col bg-gray-50">
      {/* Top Nav */}
      <header className="bg-white border-b border-gray-200 px-6 py-3 flex items-center justify-between flex-shrink-0">
        <div className="flex items-center gap-3">
          <div className="p-1.5 bg-primary-100 rounded-lg">
            <MessageSquare className="w-5 h-5 text-primary-600" />
          </div>
          <h1 className="text-lg font-bold text-gray-900">ConvoIntel</h1>
          <span className="text-xs bg-primary-50 text-primary-600 px-2 py-0.5 rounded-full font-medium">AI Analytics</span>
        </div>

        <nav className="flex items-center gap-1">
          <button
            onClick={() => setAppView('chat')}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
              appView === 'chat'
                ? 'bg-primary-50 text-primary-700'
                : 'text-gray-600 hover:bg-gray-100'
            }`}
          >
            <MessageSquare className="w-4 h-4" /> Chat
          </button>
          <button
            onClick={() => setAppView('dashboard')}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
              appView === 'dashboard'
                ? 'bg-primary-50 text-primary-700'
                : 'text-gray-600 hover:bg-gray-100'
            }`}
          >
            <BarChart3 className="w-4 h-4" /> Dashboard
          </button>
        </nav>

        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2 text-sm text-gray-600">
            <User className="w-4 h-4" />
            <span>{user?.username}</span>
          </div>
          <button onClick={handleLogout} className="text-gray-400 hover:text-red-500 transition-colors" title="Logout">
            <LogOut className="w-4 h-4" />
          </button>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 overflow-hidden p-6">
        {appView === 'chat' ? <ChatWindow /> : <Dashboard />}
      </main>
    </div>
  );
}
