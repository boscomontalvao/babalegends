export interface Group {
  id: string;
  name: string;
  allowMemberScheduling: boolean;
  myRole: GroupRole;
}

export type GroupRole = 'ADMIN' | 'MEMBER';

export const GROUP_ROLE_LABELS: Record<GroupRole, string> = {
  ADMIN: 'Admin',
  MEMBER: 'Membro',
};

export interface Member {
  userId: string;
  name: string;
  picture: string | null;
  role: GroupRole;
  overall: number;
  calibrated: boolean;
}

export interface CreateGroupRequest {
  name: string;
  allowMemberScheduling?: boolean;
}

export interface UpdateGroupRequest {
  name?: string;
  allowMemberScheduling?: boolean;
}

export interface AddMemberRequest {
  email: string;
}

export interface ChangeMemberRoleRequest {
  role: GroupRole;
}

export type CardAttributeKey =
  | 'PACE'
  | 'SHOOTING'
  | 'PASSING'
  | 'DRIBBLING'
  | 'DEFENDING'
  | 'PHYSICALITY';

export type UpdateGroupCardRequest =
  | { overall: number; attributes?: never }
  | { attributes: Partial<Record<CardAttributeKey, number>>; overall?: never };
