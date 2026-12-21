import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Mail } from 'lucide-react';
import { AuthCardLayout } from '../../components/AuthCardLayout';
import { Button } from '../../components/Button';
import { InputField } from '../../components/InputField';
import { PasswordField } from '../../components/PasswordField';
import type { LoginPayload } from '../../interfaces/auth';
import { notify } from '../../adapters/notify';

export const Login = () => {
  const [formData, setFormData] = useState<LoginPayload>({
    username: '',
    password: '',
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    if (!formData.username.trim() || !formData.password.trim()) {
      notify.error('Preencha o e-mail e a palavra-passe.');
      return;
    }

    setIsLoading(true);
    setTimeout(() => {
      setIsLoading(false);
      notify.success('Login validado! (mock Fase 3)');
      console.log('Payload pronto para POST /api/auth/login:', formData);
    }, 800);
  };

  return (
    <AuthCardLayout
      badge='Acesso Seguro'
      title='Bem-vindo de volta'
      subtitle='Entre com as suas credenciais para aceder ao seu espaço privado.'
      footer={
        <>
          Ainda não possui uma conta?{' '}
          <Link
            to='/register'
            className='font-semibold text-cyan-400 transition hover:text-cyan-300'
          >
            Criar Conta
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className='space-y-5'>
        <InputField
          id='username'
          name='username'
          type='email'
          label='E-mail'
          icon={Mail}
          required
          value={formData.username}
          onChange={handleChange}
          placeholder='seu@email.com'
        />

        <PasswordField
          id='password'
          name='password'
          label='Senha'
          required
          value={formData.password}
          onChange={handleChange}
          placeholder='A sua palavra-passe'
        />

        <Button
          type='submit'
          fullWidth
          isLoading={isLoading}
          loadingText='A entrar...'
          className='mt-2 py-3.5'
        >
          Entrar
          <ArrowRight className='h-4 w-4' />
        </Button>
      </form>
    </AuthCardLayout>
  );
};
