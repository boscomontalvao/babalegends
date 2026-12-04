import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { PlayerCard } from 'app/shared/player-card/card.model';
import {
  AddMemberRequest,
  ChangeMemberRoleRequest,
  CreateGroupRequest,
  Group,
  Member,
  UpdateGroupCardRequest,
  UpdateGroupRequest,
} from 'app/features/groups/data-access/group.model';

@Service()
export class GroupsApi {
  private readonly http = inject(HttpClient);

  public listGroups(): Observable<Group[]> {
    return this.http.get<Group[]>('/groups');
  }

  public listGroupMembers(groupId: string): Observable<Member[]> {
    return this.http.get<Member[]>(`/groups/${groupId}/members`);
  }

  public createGroup(request: CreateGroupRequest): Observable<Group> {
    return this.http.post<Group>('/groups', request);
  }

  public updateGroup(groupId: string, request: UpdateGroupRequest): Observable<Group> {
    return this.http.patch<Group>(`/groups/${groupId}`, request);
  }

  public addGroupMember(groupId: string, request: AddMemberRequest): Observable<Member> {
    return this.http.post<Member>(`/groups/${groupId}/members`, request);
  }

  public changeGroupMemberRole(
    groupId: string,
    userId: string,
    request: ChangeMemberRoleRequest,
  ): Observable<Member> {
    return this.http.patch<Member>(`/groups/${groupId}/members/${userId}`, request);
  }

  public removeGroupMember(groupId: string, userId: string): Observable<void> {
    return this.http.delete<void>(`/groups/${groupId}/members/${userId}`);
  }

  public getMyGroupCard(groupId: string): Observable<PlayerCard> {
    return this.http.get<PlayerCard>(`/groups/${groupId}/cards/me`);
  }

  public getMemberGroupCard(groupId: string, userId: string): Observable<PlayerCard> {
    return this.http.get<PlayerCard>(`/groups/${groupId}/members/${userId}/card`);
  }

  public updateMemberGroupCard(
    groupId: string,
    userId: string,
    request: UpdateGroupCardRequest,
  ): Observable<PlayerCard> {
    return this.http.patch<PlayerCard>(`/groups/${groupId}/members/${userId}/card`, request);
  }
}
