import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import { MainRouter } from './routers/MainRouter';
import { AuthProvider } from './contexts/AuthContext';

function App() {
  return (
    <AuthProvider>
      <MainRouter />
      <ToastContainer
        position='bottom-right'
        autoClose={3500}
        newestOnTop
        theme='dark'
      />
    </AuthProvider>
  );
}

export default App;
