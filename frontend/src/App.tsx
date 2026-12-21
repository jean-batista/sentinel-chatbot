import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import { MainRouter } from './routers/MainRouter';

function App() {
  return (
    <>
      <MainRouter />
      <ToastContainer
        position='bottom-right'
        autoClose={3500}
        newestOnTop
        theme='dark'
      />
    </>
  );
}

export default App;
