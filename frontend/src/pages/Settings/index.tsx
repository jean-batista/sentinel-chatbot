import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Calendar, Lock, Mail, Trash2, User } from 'lucide-react';
import { Button } from '../../components/Button';
import { InputField } from '../../components/InputField';
import { PasswordField } from '../../components/PasswordField';
import type { PasswordUpdateState, UserProfile } from '../../interfaces/auth';
import { notify } from '../../adapters/notify';

export const Settings = () => {
  const [profile, setProfile] = useState<UserProfile>({
    firstName: 'Jean',
    lastName: 'Batista',
    birthDate: '2000-01-01',
  });

  const [username, setUsername] = useState('jean@exemplo.com');

  const [passwords, setPasswords] = useState<PasswordUpdateState>({
    oldPassword: '',
    newPassword: '',
    confirmNewPassword: '',
  });

  const [showDeactivateConfirm, setShowDeactivateConfirm] = useState(false);

  const handleProfileSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    notify.success('Perfil atualizado com sucesso (mock).');
  };

  const handleUsernameSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!username.trim()) {
      notify.error('Informe um e-mail válido.');
      return;
    }
    notify.success(
      'E-mail de acesso atualizado. Um novo token JWT será emitido na Fase 3.',
    );
  };

  const handlePasswordSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (passwords.newPassword.length < 8) {
      notify.error('A nova senha deve ter no mínimo 8 caracteres.');
      return;
    }
    if (passwords.newPassword !== passwords.confirmNewPassword) {
      notify.error('As novas senhas não coincidem.');
      return;
    }
    if (passwords.oldPassword === passwords.newPassword) {
      notify.error('A nova senha não pode ser igual à senha atual.');
      return;
    }
    setPasswords({ oldPassword: '', newPassword: '', confirmNewPassword: '' });
    notify.success('Senha atualizada com sucesso (mock).');
  };

  const handleDeactivateAccount = () => {
    setShowDeactivateConfirm(false);
    notify.warning(
      'Conta marcada para desativação (active: false). Na Fase 3 redirecionará para /login.',
    );
  };

  return (
    <div className='flex h-full w-full flex-col overflow-y-auto bg-neutral-950'>
      <header className='sticky top-0 z-20 border-b border-white/5 bg-neutral-950/80 px-6 py-4 backdrop-blur-md'>
        <div className='mx-auto flex max-w-4xl items-center justify-between'>
          <Link to='/chat' className='flex items-center gap-2'>
            <div className='flex h-8 w-8 items-center justify-center rounded-lg bg-cyan-500 shadow-[0_0_15px_rgba(6,182,212,0.4)]'>
              <span className='text-lg font-bold text-black'>S</span>
            </div>
            <span className='text-lg font-bold uppercase tracking-tight'>
              Sentinel
            </span>
          </Link>

          <Link
            to='/chat'
            className='flex items-center gap-2 rounded-xl border border-neutral-800 px-4 py-2 text-sm font-medium text-neutral-300 transition hover:border-cyan-500/50 hover:text-white'
          >
            <ArrowLeft className='h-4 w-4' />
            Voltar ao Terminal
          </Link>
        </div>
      </header>

      <main className='mx-auto w-full max-w-4xl flex-1 px-6 py-10'>
        <div className='mb-10'>
          <h1 className='mb-2 text-3xl font-bold tracking-tight'>
            Configurações
          </h1>
          <p className='text-sm text-neutral-400'>
            Gerencie sua identidade, credenciais de acesso e protocolos de
            segurança.
          </p>
        </div>

        <div className='space-y-8 pb-16'>
          {/* 1. Informações do Usuário */}
          <section className='rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md'>
            <h2 className='mb-6 flex items-center gap-2.5 text-xl font-bold'>
              <User className='h-5 w-5 text-cyan-500' />
              Informações do Usuário
            </h2>

            <form onSubmit={handleProfileSubmit} className='space-y-6'>
              <div className='grid grid-cols-1 gap-6 md:grid-cols-2'>
                <InputField
                  id='firstName'
                  type='text'
                  label='Primeiro Nome'
                  required
                  value={profile.firstName}
                  onChange={e =>
                    setProfile(prev => ({
                      ...prev,
                      firstName: e.target.value,
                    }))
                  }
                />

                <InputField
                  id='lastName'
                  type='text'
                  label='Sobrenome'
                  required
                  value={profile.lastName}
                  onChange={e =>
                    setProfile(prev => ({
                      ...prev,
                      lastName: e.target.value,
                    }))
                  }
                />

                <div className='max-w-sm md:col-span-2'>
                  <InputField
                    id='birthDate'
                    type='date'
                    label='Data de Nascimento'
                    icon={Calendar}
                    required
                    value={profile.birthDate}
                    onChange={e =>
                      setProfile(prev => ({
                        ...prev,
                        birthDate: e.target.value,
                      }))
                    }
                    className='[color-scheme:dark]'
                  />
                </div>
              </div>

              <Button type='submit'>Atualizar Perfil</Button>
            </form>
          </section>

          {/* 2. E-mail de Acesso */}
          <section className='rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md'>
            <h2 className='mb-2 flex items-center gap-2.5 text-xl font-bold'>
              <Mail className='h-5 w-5 text-cyan-500' />
              E-mail de Acesso
            </h2>
            <p className='mb-6 text-sm text-neutral-400'>
              Ao alterar seu e-mail, um novo token de autenticação será gerado
              automaticamente.
            </p>

            <form
              onSubmit={handleUsernameSubmit}
              className='flex flex-col gap-4 sm:flex-row sm:items-end'
            >
              <div className='flex-1'>
                <InputField
                  id='username'
                  type='email'
                  label='E-mail (Username)'
                  icon={Mail}
                  required
                  value={username}
                  onChange={e => setUsername(e.target.value)}
                />
              </div>

              <Button type='submit' variant='outline'>
                Alterar E-mail
              </Button>
            </form>
          </section>

          {/* 3. Segurança da Conta */}
          <section className='rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md'>
            <h2 className='mb-6 flex items-center gap-2.5 text-xl font-bold'>
              <Lock className='h-5 w-5 text-cyan-500' />
              Segurança da Conta
            </h2>

            <form
              onSubmit={handlePasswordSubmit}
              className='max-w-md space-y-4'
            >
              <PasswordField
                id='oldPassword'
                label='Senha Atual'
                required
                value={passwords.oldPassword}
                onChange={e =>
                  setPasswords(prev => ({
                    ...prev,
                    oldPassword: e.target.value,
                  }))
                }
                placeholder='••••••••'
              />

              <PasswordField
                id='newPassword'
                label='Nova Senha'
                required
                minLength={8}
                value={passwords.newPassword}
                onChange={e =>
                  setPasswords(prev => ({
                    ...prev,
                    newPassword: e.target.value,
                  }))
                }
                placeholder='Mínimo 8 caracteres'
              />

              <PasswordField
                id='confirmNewPassword'
                label='Confirmar Nova Senha'
                showToggle={false}
                required
                minLength={8}
                value={passwords.confirmNewPassword}
                onChange={e =>
                  setPasswords(prev => ({
                    ...prev,
                    confirmNewPassword: e.target.value,
                  }))
                }
                placeholder='Repita a nova senha'
              />

              <Button type='submit' variant='outline'>
                Atualizar Senha
              </Button>
            </form>
          </section>

          {/* 4. Zona de Perigo */}
          <section className='rounded-3xl border border-red-900/40 bg-red-950/10 p-8'>
            <h2 className='mb-2 flex items-center gap-2.5 text-xl font-bold text-red-500'>
              <Trash2 className='h-5 w-5' />
              Zona de Perigo
            </h2>
            <p className='mb-6 text-sm text-neutral-400'>
              Ao desativar sua conta, suas mensagens permanecerão criptografadas
              (BlackBox), mas você perderá o acesso ao terminal.
            </p>

            <div className='flex flex-col gap-4 rounded-2xl border border-red-900/30 bg-red-950/20 p-5 sm:flex-row sm:items-center sm:justify-between'>
              <div>
                <p className='font-bold text-red-400'>Status da Conta: Ativa</p>
                <p className='text-[10px] font-bold uppercase tracking-widest text-red-400/60'>
                  Protocolo active: true
                </p>
              </div>

              {!showDeactivateConfirm ? (
                <Button
                  type='button'
                  variant='danger'
                  onClick={() => setShowDeactivateConfirm(true)}
                >
                  Desativar Conta
                </Button>
              ) : (
                <div className='flex items-center gap-2'>
                  <Button
                    type='button'
                    variant='ghost'
                    className='px-4 py-2 text-xs'
                    onClick={() => setShowDeactivateConfirm(false)}
                  >
                    Cancelar
                  </Button>
                  <Button
                    type='button'
                    variant='danger'
                    className='px-4 py-2 text-xs'
                    onClick={handleDeactivateAccount}
                  >
                    Confirmar Desativação
                  </Button>
                </div>
              )}
            </div>
          </section>
        </div>
      </main>
    </div>
  );
};
