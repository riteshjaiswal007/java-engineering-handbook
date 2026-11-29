package lld.library.repository;

import lld.library.model.Member;
import lld.library.model.Member;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory member repository. */
public class MemberRepository {
    private final ConcurrentHashMap<String, Member> members = new ConcurrentHashMap<>();

    public void add(Member member) {
        members.put(member.getMemberId(), member);
    }

    public Optional<Member> findById(String memberId) {
        return Optional.ofNullable(members.get(memberId));
    }
}
