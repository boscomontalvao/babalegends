import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { AddMemberRequest, CreateGroupRequest, Group, Member } from './group.model';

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

  public addGroupMember(groupId: string, request: AddMemberRequest): Observable<Member> {
    return this.http.post<Member>(`/groups/${groupId}/members`, request);
  }
}
