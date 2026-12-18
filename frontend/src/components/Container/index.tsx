type ContainerProps = {
  children: React.ReactNode;
};

export const Container = ({ children }: ContainerProps) => {
  return (
    <div className='flex justify-between items-center px-8 py-6 max-w-7xl mx-auto'>
      {children}
    </div>
  );
};
