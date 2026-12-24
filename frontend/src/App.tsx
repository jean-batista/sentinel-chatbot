import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import { MainRouter } from './routers/MainRouter';
import { AuthProvider } from './contexts/AuthContext';
import { ChatProvider } from './contexts/ChatContext';

function App() {
  return (
    <AuthProvider>
      <ChatProvider>
        <MainRouter />
        <ToastContainer
          position='bottom-right'
          autoClose={3500}
          newestOnTop
          theme='dark'
        />
      </ChatProvider>
    </AuthProvider>
  );
}

export default App;
