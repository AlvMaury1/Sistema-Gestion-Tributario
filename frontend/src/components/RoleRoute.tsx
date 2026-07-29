import { ReactNode } from "react";
import { useIdentity, type RolCodigo } from "../hooks/useIdentity";
import { Forbidden } from "../pages/Forbidden";
import { Skeleton } from "antd";

interface Props {
  allow: RolCodigo[];
  children: ReactNode;
}

export function RoleRoute({ allow, children }: Props) {
  const { rol, isLoading } = useIdentity();

  if (isLoading) {
    return <Skeleton active style={{ padding: 32 }} />;
  }

  if (!rol || !allow.includes(rol)) {
    return <Forbidden />;
  }

  return <>{children}</>;
}
