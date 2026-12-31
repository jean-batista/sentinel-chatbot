import React, { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowRight, Calendar, Mail, User } from 'lucide-react';
import { AuthCardLayout } from '../../components/AuthCardLayout';
import { Button } from '../../components/Button';
import { InputField } from '../../components/InputField';
import { PasswordField } from '../../components/PasswordField';
import type { RegisterFormState } from '../../interfaces/auth';
import { notify } from '../../adapters/notify';
import { authService } from '../../services/authService';
import { ApiError } from '../../adapters/httpClient';

export const Register = () => {
  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = useState(false);

  const [formData, setFormData] = useState<RegisterFormState>({
    firstName: '',
    lastName: '',
    birthDate: '',
    username: '',
    password: '',
    confirmPassword: '',
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    if (formData.password.length < 8) {
      notify.error('A senha deve ter pelo menos 8 caracteres.');
      return;
    }

    if (formData.password !== formData.confirmPassword) {
      notify.error('As senhas não coincidem.');
      return;
    }

    try {
      setIsSubmitting(true);
      await authService.register({
        firstName: formData.firstName.trim(),
        lastName: formData.lastName.trim(),
        birthDate: formData.birthDate,
        username: formData.username.trim(),
        password: formData.password,
      });
      notify.success('Conta criada com sucesso! Faça login para continuar.');
      navigate('/login');
    } catch (error) {
      if (error instanceof ApiError) {
        notify.error(error.message);
      } else {
        notify.error('Não foi possível criar a conta.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <AuthCardLayout
      badge='Acesso Seguro'
      title='Criar Conta'
      subtitle='Inicie a sua sessão privada com criptografia AES-256 e IA local.'
      maxWidth='lg'
      footer={
        <>
          Já possui uma conta?{' '}
          <Link
            to='/login'
            className='font-semibold text-cyan-400 transition hover:text-cyan-300'
          >
            Fazer Login
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className='space-y-5'>
        <div className='grid grid-cols-1 gap-4 sm:grid-cols-2'>
          <InputField
            id='firstName'
            name='firstName'
            type='text'
            label='Primeiro Nome'
            icon={User}
            required
            value={formData.firstName}
            onChange={handleChange}
            placeholder='Nome'
          />

          <InputField
            id='lastName'
            name='lastName'
            type='text'
            label='Sobrenome'
            icon={User}
            required
            value={formData.lastName}
            onChange={handleChange}
            placeholder='Sobrenome'
          />
        </div>

        <InputField
          id='birthDate'
          name='birthDate'
          type='date'
          label='Data de Nascimento'
          helperText='Mínimo 18 anos'
          icon={Calendar}
          required
          value={formData.birthDate}
          onChange={handleChange}
          className='[color-scheme:dark]'
        />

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

        <div className='grid grid-cols-1 gap-4 sm:grid-cols-2'>
          <PasswordField
            id='password'
            name='password'
            label='Senha'
            required
            minLength={8}
            value={formData.password}
            onChange={handleChange}
            placeholder='Mín. 8 caracteres'
          />

          <PasswordField
            id='confirmPassword'
            name='confirmPassword'
            label='Confirmar Senha'
            required
            minLength={8}
            value={formData.confirmPassword}
            onChange={handleChange}
            placeholder='Repita a senha'
          />
        </div>

        <Button
          type='submit'
          fullWidth
          isLoading={isLoading}
          loadingText='Criando conta...'
          className='mt-2 py-3.5'
        >
          Criar Conta
          <ArrowRight className='h-4 w-4' />
        </Button>
      </form>
    </AuthCardLayout>
  );
};
