package com.ccc.pojo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "chat_conversation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"userOne", "userTwo", "messages"})
public class ChatConversation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    @EqualsAndHashCode.Include
    private Integer id;

    @JoinColumn(name = "user_one_id", referencedColumnName = "id")
    @ManyToOne(fetch = FetchType.LAZY)
    private User userOne;

    @JoinColumn(name = "user_two_id", referencedColumnName = "id")
    @ManyToOne(fetch = FetchType.LAZY)
    private User userTwo;

    @Column(name = "last_message")
    private String lastMessage;

    @Column(name = "last_message_time")
    private Date lastMessageTime;

    @Column(name = "created_at")
    private Date createdAt;

    @OneToMany(mappedBy = "conversation")
    private Set<ChatMessage> messages;
}
