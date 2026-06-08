import React, { useCallback, useContext, useEffect, useRef, useState } from "react";
import { Alert } from "react-bootstrap";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import cookies from "react-cookies";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { ArrowLeft, MessageCircle, Send, UserIcon } from "lucide-react";
import MySpinner from "../../components/MySpinner";
import { MyUserContext } from "../../utils/contexts/MyUserContext";
import { authApis, endpoints } from "../../configs/Apis";

const Chat = () => {
  const { user } = useContext(MyUserContext);
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const targetChefId = searchParams.get("chefId");

  const [conversations, setConversations] = useState([]);
  const [selectedConversation, setSelectedConversation] = useState(null);
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [err, setErr] = useState("");

  const messagesContainerRef = useRef(null);
  const stompClientRef = useRef(null);
  const selectedConversationRef = useRef(null);

  const getApi = useCallback(() => {
    const token = cookies.load("token");
    return token ? authApis(token) : null;
  }, []);

  const scrollToBottom = () => {
    if (messagesContainerRef.current) {
      messagesContainerRef.current.scrollTo({
        top: messagesContainerRef.current.scrollHeight,
        behavior: "smooth",
      });
    }
  };

  const loadUnreadCount = useCallback(async () => {
    const api = getApi();
    if (!api) return;

    const res = await api.get(endpoints["chat-unread-count"]);
    setUnreadCount(res.data?.count || 0);
  }, [getApi]);

  const loadConversations = useCallback(async () => {
    const api = getApi();
    if (!api) return [];

    const res = await api.get(endpoints["chat-conversations"]);
    const data = res.data || [];
    setConversations(data);
    return data;
  }, [getApi]);

  const loadMessages = useCallback(
    async (conversationId) => {
      const api = getApi();
      if (!api) return;

      const res = await api.get(endpoints["chat-messages"](conversationId));
      setMessages(res.data || []);
      await loadUnreadCount();
      setTimeout(scrollToBottom, 100);
    },
    [getApi, loadUnreadCount],
  );

  const openConversation = useCallback(
    async (conversation) => {
      setSelectedConversation(conversation);
      selectedConversationRef.current = conversation;
      await loadMessages(conversation.id);
    },
    [loadMessages],
  );

  const getOrCreateConversation = useCallback(
    async (recipientId) => {
      const api = getApi();
      if (!api) return null;

      const res = await api.post(endpoints["chat-create-conversation"](recipientId));
      const conversation = res.data;
      await loadConversations();
      return conversation;
    },
    [getApi, loadConversations],
  );

  useEffect(() => {
    selectedConversationRef.current = selectedConversation;
  }, [selectedConversation]);

  useEffect(() => {
    const bootstrap = async () => {
      if (!user) {
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError(null);
        const loadedConversations = await loadConversations();
        await loadUnreadCount();

        if (targetChefId) {
          const existingConversation = loadedConversations.find((conversation) =>
            conversation.participants?.includes(String(targetChefId)),
          );
          const conversation =
            existingConversation || (await getOrCreateConversation(targetChefId));

          if (conversation) {
            await openConversation(conversation);
            navigate("/chat", { replace: true });
          }
        }
      } catch (error) {
        console.error("Không thể tải chat:", error);
        setError("Không thể tải chat. Hãy kiểm tra backend và đăng nhập lại.");
      } finally {
        setLoading(false);
      }
    };

    bootstrap();
  }, [
    getOrCreateConversation,
    loadConversations,
    loadUnreadCount,
    navigate,
    openConversation,
    targetChefId,
    user,
  ]);

  useEffect(() => {
    if (!user) return undefined;

    const socketUrl =
      process.env.REACT_APP_SOCKET ||
      process.env.REACT_APP_FALLBACK_SOCKET ||
      "http://localhost:8081/ws";

    const stompClient = new Client({
      webSocketFactory: () => new SockJS(socketUrl),
      reconnectDelay: 5000,
      onConnect: () => {
        stompClient.subscribe(`/topic/chat/${user.id}`, (frame) => {
          const message = JSON.parse(frame.body);
          const activeConversation = selectedConversationRef.current;

          if (activeConversation?.id === message.conversationId) {
            setMessages((prev) =>
              prev.some((item) => item.id === message.id) ? prev : [...prev, message],
            );
            setTimeout(scrollToBottom, 100);
          }

          loadConversations();
        });

        stompClient.subscribe(`/topic/chat/unread/${user.id}`, (frame) => {
          setUnreadCount(Number(frame.body || 0));
        });
      },
    });

    stompClient.activate();
    stompClientRef.current = stompClient;

    return () => {
      stompClient.deactivate();
      stompClientRef.current = null;
    };
  }, [loadConversations, user]);

  const sendMessage = async () => {
    if (!newMessage.trim() || !selectedConversation || !user) return;

    const api = getApi();
    if (!api) return;

    try {
      setErr("");
      const res = await api.post(endpoints["chat-messages"](selectedConversation.id), {
        message: newMessage,
      });

      const sentMessage = res.data;
      setMessages((prev) =>
        prev.some((item) => item.id === sentMessage.id) ? prev : [...prev, sentMessage],
      );
      setNewMessage("");
      await loadConversations();
      setTimeout(scrollToBottom, 100);
    } catch (error) {
      console.error("Không thể gửi tin nhắn:", error);
      setErr("Lỗi khi gửi tin nhắn!");
    }
  };

  const formatTime = (timestamp) => {
    if (!timestamp) return "";
    return new Date(timestamp).toLocaleTimeString("vi-VN", {
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const getOtherUserName = (conversation) => {
    if (!conversation) return "Người dùng";
    if (conversation.otherUser) {
      const fullName = `${conversation.otherUser.lastName || ""} ${
        conversation.otherUser.firstName || ""
      }`.trim();
      return fullName || conversation.otherUser.username || "Người dùng";
    }

    return conversation.participantNames?.[
      conversation.participants?.find((id) => String(id) !== String(user?.id))
    ] || "Người dùng";
  };

  if (loading) {
    return (
      <div className="h-screen flex items-center justify-center">
        <MySpinner />
      </div>
    );
  }

  if (!user) {
    return (
      <div className="mt-10 text-center font-bold text-xl">
        Vui lòng đăng nhập để chat!
      </div>
    );
  }

  if (error) {
    return (
      <div className="mt-10 text-center text-red-500 font-bold text-xl">
        Lỗi: {error}
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 h-[calc(100vh-80px)] flex flex-col">
      <div className="flex items-center justify-between mb-6">
        <div>
          <Link
            to="/"
            className="flex items-center gap-2 text-primary hover:text-primary/80 mb-2 font-medium no-underline"
          >
            <ArrowLeft className="w-4 h-4" /> Về trang chủ
          </Link>
          <h1 className="text-2xl font-bold text-foreground flex items-center gap-2">
            Tin nhắn của tôi
            {unreadCount > 0 && (
              <span className="bg-red-500 text-white text-xs px-2.5 py-1 rounded-full font-bold">
                {unreadCount} tin mới
              </span>
            )}
          </h1>
        </div>
      </div>

      {err && (
        <Alert variant="danger" className="mb-4">
          {err}
        </Alert>
      )}

      <div className="flex flex-col md:flex-row gap-6 flex-1 overflow-hidden">
        <div className="w-full md:w-1/3 lg:w-1/4 bg-card border border-border rounded-xl shadow-sm flex flex-col h-[40vh] md:h-full overflow-hidden">
          <div className="p-4 border-b border-border bg-muted/30">
            <h3 className="font-bold text-foreground">Gần đây</h3>
          </div>

          <div className="flex-1 overflow-y-auto">
            {conversations.length === 0 ? (
              <div className="text-center text-muted-foreground p-8">
                Chưa có trò chuyện nào
              </div>
            ) : (
              <div className="flex flex-col">
                {conversations.map((conversation) => (
                  <button
                    key={conversation.id}
                    onClick={() => openConversation(conversation)}
                    className={`w-full text-left p-4 border-b border-border transition-colors hover:bg-secondary/50 flex justify-between items-center ${
                      selectedConversation?.id === conversation.id
                        ? "bg-primary/5 border-l-4 border-l-primary"
                        : "border-l-4 border-l-transparent"
                    }`}
                  >
                    <div>
                      <div
                        className={`font-bold ${
                          selectedConversation?.id === conversation.id
                            ? "text-primary"
                            : "text-foreground"
                        }`}
                      >
                        {getOtherUserName(conversation)}
                      </div>
                      <div className="text-xs text-muted-foreground mt-1 truncate max-w-[180px]">
                        {conversation.lastMessage || "Chưa có tin nhắn"}
                      </div>
                    </div>
                    <div className="flex flex-col items-end gap-1 ml-2">
                      {conversation.lastMessageTime && (
                        <span className="text-[10px] text-muted-foreground whitespace-nowrap">
                          {formatTime(conversation.lastMessageTime)}
                        </span>
                      )}
                      {conversation.unreadCount > 0 && (
                        <span className="bg-red-500 text-white text-[10px] rounded-full px-2 py-0.5">
                          {conversation.unreadCount}
                        </span>
                      )}
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="w-full md:w-2/3 lg:w-3/4 bg-card border border-border rounded-xl shadow-sm flex flex-col h-[50vh] md:h-full">
          {selectedConversation ? (
            <>
              <div className="p-4 border-b border-border flex items-center gap-3 bg-muted/10">
                <div className="w-10 h-10 bg-primary/20 rounded-full flex items-center justify-center">
                  <UserIcon className="w-5 h-5 text-primary" />
                </div>
                <div>
                  <h2 className="font-bold text-foreground text-lg leading-tight">
                    {getOtherUserName(selectedConversation)}
                  </h2>
                  <p className="text-xs text-green-600 font-medium flex items-center gap-1">
                    <span className="w-2 h-2 rounded-full bg-green-500"></span>
                    Realtime qua WebSocket
                  </p>
                </div>
              </div>

              <div
                className="flex-1 overflow-y-auto p-4 space-y-4 bg-secondary/10"
                ref={messagesContainerRef}
              >
                {messages.length === 0 ? (
                  <div className="h-full flex flex-col items-center justify-center text-muted-foreground">
                    <MessageCircle className="w-12 h-12 mb-2 opacity-20" />
                    <p>Hãy gửi lời chào để bắt đầu cuộc trò chuyện!</p>
                  </div>
                ) : (
                  messages.map((message) => {
                    const isMine = String(message.senderId) === String(user.id);
                    return (
                      <div
                        key={message.id}
                        className={`flex ${isMine ? "justify-end" : "justify-start"}`}
                      >
                        <div
                          className={`max-w-[80%] md:max-w-[70%] px-4 py-2.5 rounded-2xl ${
                            isMine
                              ? "bg-primary text-primary-foreground rounded-br-sm"
                              : "bg-background border border-border text-foreground rounded-bl-sm shadow-sm"
                          }`}
                        >
                          <p className="m-0 break-words text-sm">{message.message}</p>
                          <p
                            className={`text-[10px] mt-1 m-0 ${
                              isMine
                                ? "text-primary-foreground/70 text-right"
                                : "text-muted-foreground text-left"
                            }`}
                          >
                            {formatTime(message.timestamp)}
                          </p>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>

              <div className="p-4 border-t border-border bg-background rounded-b-xl">
                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    sendMessage();
                  }}
                  className="flex gap-3"
                >
                  <input
                    type="text"
                    placeholder="Nhập tin nhắn của bạn..."
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    className="flex-1 px-4 py-2.5 border border-border rounded-full bg-secondary/30 text-foreground focus:outline-none focus:ring-2 focus:ring-primary focus:bg-background transition-all"
                  />
                  <button
                    type="submit"
                    disabled={!newMessage.trim()}
                    className="bg-primary hover:bg-primary/90 text-primary-foreground disabled:opacity-50 disabled:cursor-not-allowed w-11 h-11 rounded-full flex items-center justify-center shrink-0 transition-transform active:scale-95 shadow-sm"
                  >
                    <Send className="w-5 h-5 ml-1" />
                  </button>
                </form>
              </div>
            </>
          ) : (
            <div className="flex-1 flex flex-col items-center justify-center text-muted-foreground bg-secondary/5">
              <MessageCircle className="w-16 h-16 mb-4 opacity-20" />
              <h4 className="font-semibold text-lg text-foreground">
                Hộp thư của bạn
              </h4>
              <p>Chọn một cuộc trò chuyện từ danh sách để bắt đầu</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Chat;
