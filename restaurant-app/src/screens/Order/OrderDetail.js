import { useCallback, useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { message } from "antd";
import cookies from "react-cookies";
import {
  Alert,
  Badge,
  Button,
  Card,
  Col,
  Container,
  Form,
  Image,
  Modal,
  Row,
} from "react-bootstrap";
import { Star as StarIcon } from "lucide-react";
import { authApis, endpoints } from "../../configs/Apis";
import MySpinner from "../../components/MySpinner";

const formatCurrency = (amount) => `${Number(amount || 0).toLocaleString("vi-VN")} đ`;

const OrderDetail = () => {
  const { orderId } = useParams();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [orderData, setOrderData] = useState(null);
  const [showRatingModal, setShowRatingModal] = useState(false);
  const [selectedDish, setSelectedDish] = useState(null);
  const [rating, setRating] = useState(5);
  const [ratingContent, setRatingContent] = useState("");
  const [submittingRating, setSubmittingRating] = useState(false);
  const [myRatings, setMyRatings] = useState({});
  const [error, setError] = useState("");

  const order = orderData?.order;
  const items = orderData?.items || [];

  const loadMyRating = useCallback(async (dishId) => {
    try {
      const response = await authApis(cookies.load("token")).get(
        endpoints["my-rating"](dishId),
      );
      const ratingData = response.data;
      setMyRatings((current) => ({ ...current, [dishId]: ratingData }));
      return ratingData;
    } catch (requestError) {
      if (requestError.response?.status === 204) {
        setMyRatings((current) => ({ ...current, [dishId]: null }));
        return null;
      }
      console.error("Could not load rating:", requestError);
      return null;
    }
  }, []);

  useEffect(() => {
    const loadOrderDetail = async () => {
      try {
        setLoading(true);
        const response = await authApis(cookies.load("token")).get(
          endpoints["order-detail"](orderId),
        );
        setOrderData(response.data);
      } catch (requestError) {
        console.error("Could not load order detail:", requestError);
        message.error("Không thể tải chi tiết đơn hàng.");
      } finally {
        setLoading(false);
      }
    };

    loadOrderDetail();
  }, [orderId]);

  useEffect(() => {
    orderData?.items?.forEach((item) => loadMyRating(item.dishId));
  }, [orderData, loadMyRating]);

  const openRatingModal = async (dish) => {
    setSelectedDish(dish);
    const existingRating = await loadMyRating(dish.dishId);
    setRating(existingRating?.point || 5);
    setRatingContent(existingRating?.content || "");
    setError("");
    setShowRatingModal(true);
  };

  const closeRatingModal = () => {
    setShowRatingModal(false);
    setSelectedDish(null);
    setRating(5);
    setRatingContent("");
    setError("");
  };

  const submitRating = async () => {
    if (!selectedDish) return;

    if (!ratingContent.trim()) {
      setError("Vui lòng nhập nội dung đánh giá.");
      return;
    }

    try {
      setSubmittingRating(true);
      const params = new URLSearchParams({
        point: String(rating),
        content: ratingContent.trim(),
      });
      const api = authApis(cookies.load("token"));
      const existingRating = myRatings[selectedDish.dishId];

      if (existingRating) {
        await api.patch(endpoints["update-rating"](selectedDish.dishId), params, {
          headers: { "Content-Type": "application/x-www-form-urlencoded" },
        });
        message.success("Đã cập nhật đánh giá.");
      } else {
        await api.post(endpoints["dish-rating"](selectedDish.dishId), params, {
          headers: { "Content-Type": "application/x-www-form-urlencoded" },
        });
        message.success("Đánh giá đã được gửi.");
      }

      await loadMyRating(selectedDish.dishId);
      closeRatingModal();
    } catch (requestError) {
      console.error("Could not submit rating:", requestError);
      setError("Không thể gửi đánh giá. Vui lòng thử lại.");
    } finally {
      setSubmittingRating(false);
    }
  };

  if (loading || !order) {
    return (
      <div className="text-center py-5">
        <MySpinner />
      </div>
    );
  }

  return (
    <Container className="my-5" style={{ maxWidth: "700px" }}>
      <Button
        variant="link"
        as={Link}
        to="/profile"
        className="text-decoration-none mb-3 p-0 text-muted"
      >
        <i className="fas fa-arrow-left me-2" /> Quay lại lịch sử
      </Button>

      <Card className="shadow-lg border-0 rounded-4">
        <Card.Header className="bg-white border-bottom-0 pt-4 pb-0 px-4">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4 className="fw-bold mb-0 text-dark">Đơn hàng #{order.id}</h4>
            <Badge
              bg={order.statusPay === "COMPLETED" ? "success" : "warning"}
              className="px-3 py-2 rounded-pill fs-6 shadow-sm"
            >
              {order.statusPay}
            </Badge>
          </div>

          <Row className="text-muted fs-6 bg-light p-3 rounded-3 mb-4 mx-0 shadow-sm">
            <Col sm={6} className="mb-2 mb-sm-0">
              <div className="mb-1">
                <strong>Ngày đặt:</strong> {new Date(order.createdDate).toLocaleString("vi-VN")}
              </div>
              <div>
                <strong>Mã bàn:</strong> #{order.reservationId || "Trống"}
              </div>
            </Col>
            <Col sm={6}>
              <strong>Thanh toán:</strong>{" "}
              <span className="text-primary fw-semibold">{order.payment}</span>
            </Col>
          </Row>
        </Card.Header>

        <Card.Body className="px-4 pb-4">
          <h5 className="fw-bold mb-3 text-secondary">Chi tiết món ăn</h5>

          <div className="d-flex flex-column gap-3 mb-4">
            {items.map((item) => (
              <div
                key={item.dishId}
                className="d-flex align-items-center p-3 border rounded-3 bg-white shadow-sm"
              >
                <Image
                  src={item.dishImage}
                  alt={item.dishName}
                  rounded
                  style={{ width: "75px", height: "75px", objectFit: "cover" }}
                  className="me-3 border"
                />
                <div className="flex-grow-1 pt-1">
                  <h6 className="fw-bold mb-1 text-dark">
                    {item.dishName} (Phụ trách: {item.chef?.firstName} {item.chef?.lastName})
                  </h6>
                  <span className="text-muted small fw-medium">
                    {item.quantity} x {formatCurrency(item.unitPrice)}
                  </span>
                  <div className="mt-2 d-flex gap-2">
                    <Button
                      variant="outline-primary"
                      size="sm"
                      onClick={() => navigate(`/chat?chefId=${item.chef?.id}`)}
                    >
                      <i className="fas fa-comments me-2" />Chat với đầu bếp
                    </Button>
                    {order.statusPay === "COMPLETED" && (
                      <Button
                        variant="outline-warning"
                        size="sm"
                        onClick={() => openRatingModal(item)}
                      >
                        <StarIcon className="w-4 h-4 me-1" />
                        {myRatings[item.dishId] ? "Cập nhật đánh giá" : "Đánh giá"}
                      </Button>
                    )}
                  </div>
                </div>
                <div className="fw-bold text-danger fs-5">
                  {formatCurrency(item.quantity * item.unitPrice)}
                </div>
              </div>
            ))}
          </div>

          <div className="border-top pt-3 d-flex justify-content-between align-items-center mt-2">
            <span className="fw-bold fs-5 text-dark">Tổng thanh toán:</span>
            <span className="text-danger fw-bolder fs-3">{formatCurrency(order.totalPrice)}</span>
          </div>
        </Card.Body>
      </Card>

      <Modal show={showRatingModal} onHide={closeRatingModal} centered>
        <Modal.Header closeButton>
          <Modal.Title>Đánh giá món ăn</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {error && <Alert variant="danger">{error}</Alert>}
          {selectedDish && <p>Món: <strong>{selectedDish.dishName}</strong></p>}

          <Form.Group className="mb-3">
            <Form.Label>Số sao *</Form.Label>
            <div className="d-flex gap-2">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  type="button"
                  onClick={() => setRating(star)}
                  className={`p-1 border-0 bg-transparent ${
                    star <= rating ? "text-warning" : "text-secondary"
                  }`}
                  aria-label={`${star} sao`}
                >
                  <StarIcon className="w-6 h-6" fill={star <= rating ? "currentColor" : "none"} />
                </button>
              ))}
            </div>
          </Form.Group>

          <Form.Group>
            <Form.Label>Nội dung đánh giá</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              value={ratingContent}
              onChange={(event) => setRatingContent(event.target.value)}
              placeholder="Chia sẻ trải nghiệm của bạn về món này..."
            />
          </Form.Group>

          <div className="d-flex justify-content-end gap-2 mt-4">
            <Button variant="secondary" onClick={closeRatingModal} disabled={submittingRating}>
              Hủy
            </Button>
            <Button variant="primary" onClick={submitRating} disabled={submittingRating}>
              {submittingRating ? "Đang gửi..." : "Gửi đánh giá"}
            </Button>
          </div>
        </Modal.Body>
      </Modal>
    </Container>
  );
};

export default OrderDetail;
