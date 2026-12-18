export const Navbar = () => {
  return (
    <nav className='flex justify-between items-center px-8 py-6 max-w-7xl mx-auto'>
      {/* Logo */}
      <div className='flex items-center gap-2'>
        <div className='flex items-center justify-center rounded-lg bg-cyan-500 px-2.5 py-1 shadow-[0_0_15px_rgba(6,182,212,0.5)]'>
          <span className='text-xl font-bold text-black'>S</span>
        </div>
        <span className='text-xl font-bold tracking-tight uppercase'>
          Sentinel
        </span>
      </div>
      <div className='flex gap-8 text-neutral-400 font-medium'>
        <a href='#' className='hover:text-cyan-400 transition'>
          Recursos
        </a>
        <a href='#' className='hover:text-cyan-400 transition'>
          Segurança
        </a>
        <a href='#' className='hover:text-cyan-400 transition'>
          Sobre
        </a>
      </div>
      <a
        href='#'
        className='bg-cyan-600 hover:bg-cyan-500 text-white px-6 py-2 rounded-full font-semibold transition-all shadow-lg'
      >
        Login
      </a>
    </nav>
  );
};
