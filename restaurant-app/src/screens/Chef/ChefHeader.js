import { useContext, useState, useEffect, useRef } from "react";
import { Button, Container, Nav, Navbar, Badge } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";
import { MyUserContext } from "../../utils/contexts/MyUserContext";
import "./Chef.css";
import { MyOrderSocketContext } from "../../utils/contexts/MyOrderSocketContext";
import { authApis, endpoints } from "../../configs/Apis";
import cookies from "react-cookies";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

const DEFAULT_AVATAR = "/logo192.png";
const ChefHeader = () => {
  const { user } = useContext(MyUserContext);
  const { unreadCount } = useContext(MyOrderSocketContext);
  const [chatUnreadCount, setChatUnreadCount] = useState(0);
  const chatSocketRef = useRef(null);

  const nav = useNavigate();

  useEffect(() => {
    const loadUnreadCount = async () => {
      const token = cookies.load("token");
      if (!token) return;

      try {
        const res = await authApis(token).get(endpoints["chat-unread-count"]);
        setChatUnreadCount(res.data?.count || 0);
      } catch (error) {
        console.error("Không thể tải số tin nhắn chưa đọc:", error);
      }
    };

    if (user) {
      loadUnreadCount();

      const socketUrl =
        process.env.REACT_APP_SOCKET ||
        process.env.REACT_APP_FALLBACK_SOCKET ||
        "http://localhost:8081/ws";

      const stompClient = new Client({
        webSocketFactory: () => new SockJS(socketUrl),
        reconnectDelay: 5000,
        onConnect: () => {
          stompClient.subscribe(`/topic/chat/unread/${user.id}`, (message) => {
            setChatUnreadCount(Number(message.body || 0));
          });
        },
      });

      stompClient.activate();
      chatSocketRef.current = stompClient;
    }

    return () => {
      if (chatSocketRef.current) {
        chatSocketRef.current.deactivate();
        chatSocketRef.current = null;
      }
    }
  }, [user]);

  return (
    <Navbar
      bg="white"
      expand="lg"
      className="chef-navbar shadow-sm sticky-top border-bottom py-3"
    >
      <Container>
        {/* LOGO */}
        <Navbar.Brand
          as={Link}
          to="/chef"
          className="text-2xl font-bold text-success flex items-center gap-2 no-underline hover:no-underline"
          style={{ color: "#27ae60" }}
        >
          <span>eRestaurant</span>
        </Navbar.Brand>

        <Navbar.Toggle
          aria-controls="chef-navbar"
          className="border-0 shadow-none"
        />

        <Navbar.Collapse id="chef-navbar">
          {/* CENTER NAV */}
          <Nav className="mx-auto gap-3 align-items-lg-center my-3 my-lg-0">
            {/* DISH */}
            <Button as={Link} to="/chef" className="chef-nav-btn border-0">
              <i className="fas fa-utensils"></i>

              <span>Quản lý món ăn</span>
            </Button>

            {/* ORDER */}
            <Button
              as={Link}
              to="/chef-orders"
              className="chef-nav-btn border-0"
            >
              <i className="fas fa-receipt"></i>

              <span>Đơn hàng</span>
            </Button>

            {/* SOCKET */}
            <Button
              className="chef-realtime-btn border-0"
              onClick={() => nav("/realtime-orders")}
            >
              <span className="live-dot"></span>
              <span>Realtime Orders</span>
              {unreadCount > 0 && (
                <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                  {unreadCount}
                </span>
              )}
            </Button>

            {/* CHAT */}
            <Button
              as={Link}
              to="/chat"
              className="chef-nav-btn border-0 position-relative"
            >
              <i className="fas fa-comments"></i>
              <span>Tin nhắn</span>
              {chatUnreadCount > 0 && (
                <Badge
                  bg="danger"
                  className="position-absolute top-0 start-100 translate-middle"
                >
                  {chatUnreadCount}
                </Badge>
              )}
            </Button>
          </Nav>

          {/* RIGHT */}
          <div className="d-flex align-items-center gap-3">
            {user ? (
              <Button
                onClick={() => nav("/chef-profile")}
                className="chef-profile-btn border-0"
              >
                <img
                  src={user.avatar || DEFAULT_AVATAR}
                  alt="avatar"
                  onError={(event) => {
                    event.currentTarget.onerror = null;
                    event.currentTarget.src = DEFAULT_AVATAR;
                  }}
                  className="chef-profile-avatar"
                />

                <div className="d-flex flex-column text-start lh-sm">
                  <span className="chef-profile-name">{user.username}</span>

                  <small className="chef-profile-role">Chef</small>
                </div>
              </Button>
            ) : (
              <Button
                onClick={() => nav("/login")}
                className="chef-login-btn border-0"
              >
                Đăng nhập
              </Button>
            )}
          </div>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};

export default ChefHeader;
