import React from 'react';
import { Outlet, NavLink, NavLinkProps } from 'react-router-dom';
import {
  Theme,
  Header,
  HeaderName,
  HeaderGlobalBar,
  HeaderGlobalAction,
  SideNav,
  SideNavItems,
  SideNavLink,
  Content,
} from '@carbon/react';
import { Logout, Dashboard, Terminal, UserAvatar } from '@carbon/icons-react';
import { useAuth } from '../../context/AuthContext';

type RouterSideNavLinkProps = Omit<NavLinkProps, 'className' | 'style'> & {
  children: React.ReactNode;
  renderIcon?: React.ComponentType<any>;
};

const RouterSideNavLink: React.FC<RouterSideNavLinkProps> = ({
  children,
  renderIcon,
  ...navLinkProps
}) => (
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  <SideNavLink renderIcon={renderIcon} {...({ as: NavLink, ...navLinkProps } as any)}>
    {children}
  </SideNavLink>
);

const AppShell: React.FC = () => {
  const { user, logout } = useAuth();

  return (
    <Theme theme="white">
      <Header aria-label="AI Control Plane">
       
        <HeaderName prefix="">
          <span style={{ fontWeight: 600, fontSize: '3.875rem', color: '#0f62fe', letterSpacing: '0.01em' }}>
            AI Control Plane
          </span>
        </HeaderName>

        <HeaderGlobalBar>
          {user && (
            <>
              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '0.5rem',
                  padding: '0 1rem',
                  height: '100%',
                  fontSize: '0.8125rem',
                  color: '#525252',
                }}
              >
                <UserAvatar size={16} />
                <span style={{ fontWeight: 500, color: '#161616' }}>{user.username}</span>
                <span
                  style={{
                    fontSize: '0.625rem',
                    background: '#e0e0e0',
                    borderRadius: '2px',
                    padding: '1px 5px',
                    textTransform: 'uppercase',
                    letterSpacing: '0.08em',
                    color: '#525252',
                    fontWeight: 600,
                  }}
                >
                  {user.role.replace('_', ' ')}
                </span>
              </div>
              <HeaderGlobalAction
                aria-label="Logout"
                tooltipAlignment="end"
                onClick={logout}
              >
                <Logout size={20} />
              </HeaderGlobalAction>
            </>
          )}
        </HeaderGlobalBar>
      </Header>

      <SideNav aria-label="Side navigation" isFixedNav expanded isPersistent>
        <SideNavItems>
          <RouterSideNavLink to="/" end renderIcon={Dashboard}>
            Dashboard
          </RouterSideNavLink>
          <RouterSideNavLink to="/prompts" renderIcon={Terminal}>
            Prompts
          </RouterSideNavLink>
        </SideNavItems>
      </SideNav>

      <Content style={{ paddingTop: '3rem', paddingLeft: '16rem', minHeight: '100vh' }}>
        <Outlet />
      </Content>
    </Theme>
  );
};

export default AppShell;
